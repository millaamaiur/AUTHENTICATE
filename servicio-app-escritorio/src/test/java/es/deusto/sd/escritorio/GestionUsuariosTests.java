package es.deusto.sd.escritorio;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import es.deusto.sd.escritorio.dto.UsuarioDTO;
import es.deusto.sd.escritorio.entity.Usuario;
import es.deusto.sd.escritorio.service.InformesService;
import es.deusto.sd.escritorio.service.UsuariosService;

class GestionUsuariosTests {

    @Test
    void altaCreaUsuarioDeAltaYRechazaDuplicados() {
        AccesoCentralEnMemoria acceso = new AccesoCentralEnMemoria();
        UsuariosService usuarios = new UsuariosService(acceso);

        assertTrue(usuarios.altaUsuario(new UsuarioDTO("Nerea", "Goikoetxea", "99999999Z", "TRA100", "0.1,0.2")));
        Usuario creado = acceso.obtenerUsuario("TRA100").orElseThrow();
        assertTrue(creado.isEstado());
        assertNotNull(creado.getFecAlta());
        assertNull(creado.getFecBaja());

        assertFalse(usuarios.altaUsuario(new UsuarioDTO("Otra", "Persona", "00000000A", "TRA100", "0.3")));
    }

    @Test
    void altaRechazaVectorBiometricoInvalido() {
        AccesoCentralEnMemoria acceso = new AccesoCentralEnMemoria();
        UsuariosService usuarios = new UsuariosService(acceso);

        for (String vector : new String[] { "VB-0001", "", "   ", null, "0.1,,0.2", "0.1;0.2" }) {
            assertThrows(IllegalArgumentException.class,
                    () -> usuarios.altaUsuario(new UsuarioDTO("Ane", "Etxeberria", "00000000A", "TRA200", vector)));
        }
        assertTrue(acceso.obtenerUsuario("TRA200").isEmpty());
    }

    @Test
    void modificarRechazaVectorBiometricoInvalidoYNoCambiaNada() {
        AccesoCentralEnMemoria acceso = new AccesoCentralEnMemoria();
        UsuariosService usuarios = new UsuariosService(acceso);
        String vectorOriginal = acceso.obtenerUsuario("TRA001").orElseThrow().getVectorBiometrico();

        assertThrows(IllegalArgumentException.class,
                () -> usuarios.modificarUsuario("TRA001",
                        new UsuarioDTO("Ane", "Etxeberria Lasa", "11111111A", "TRA001", "VB-0001")));
        assertEquals(vectorOriginal, acceso.obtenerUsuario("TRA001").orElseThrow().getVectorBiometrico());

        assertTrue(usuarios.modificarUsuario("TRA001",
                new UsuarioDTO("Ane", "Etxeberria Lasa", "11111111A", "TRA001", "0.5, -0.5")));
    }

    @Test
    void bajaConservaUsuarioFichajesYFechaOriginal() {
        AccesoCentralEnMemoria acceso = new AccesoCentralEnMemoria();
        UsuariosService usuarios = new UsuariosService(acceso);
        Usuario usuario = acceso.obtenerUsuario("TRA001").orElseThrow();
        var fichajesAnteriores = acceso.getFichajes().stream()
                .filter(f -> f.getIdTrabajador().equals("TRA001")).toList();

        assertTrue(usuarios.bajaUsuario("TRA001"));
        assertSame(usuario, acceso.obtenerUsuario("TRA001").orElseThrow());
        assertFalse(usuario.isEstado());
        assertNotNull(usuario.getFecBaja());
        assertEquals(fichajesAnteriores, acceso.getFichajes().stream()
                .filter(f -> f.getIdTrabajador().equals("TRA001")).toList());

        // Una fecha fija permite detectar si repetir la baja la sobrescribe.
        LocalDateTime fechaOriginal = LocalDateTime.of(2026, 10, 10, 12, 0);
        usuario.setFecBaja(fechaOriginal);
        assertTrue(usuarios.bajaUsuario("TRA001"));
        assertEquals(fechaOriginal, usuario.getFecBaja());
        assertFalse(usuarios.bajaUsuario("NO-EXISTE"));
    }

    @Test
    void eliminarBorraUsuarioYSusFichajes() {
        AccesoCentralEnMemoria acceso = new AccesoCentralEnMemoria();
        UsuariosService usuarios = new UsuariosService(acceso);

        assertTrue(usuarios.eliminarUsuario("TRA001"));
        assertTrue(acceso.obtenerUsuario("TRA001").isEmpty());
        assertTrue(acceso.getFichajes().stream().noneMatch(f -> f.getIdTrabajador().equals("TRA001")));
        assertFalse(usuarios.eliminarUsuario("TRA001"));
    }

    @Test
    void informeIncluyeBajasPeroSoloCuentaFichajesDeActivos() {
        InformesService informes = new InformesService(new AccesoCentralEnMemoria());
        var informe = informes.generarInforme(
                LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 9));

        assertEquals(Set.of("TRA002", "TRA007"), Set.copyOf(informe.getAltas()));
        assertEquals(Set.of("TRA003"), Set.copyOf(informe.getBajas()));
        assertEquals(Map.of("TRA001", 2, "TRA002", 2, "TRA005", 1,
                "TRA006", 0, "TRA007", 0, "TRA008", 1),
                informe.getFichajesCorrectosPorTrabajador());
    }

    @Test
    void informeIncluyeLasFechasDelPeriodoYRechazaFinAnteriorAInicio() {
        InformesService informes = new InformesService(new AccesoCentralEnMemoria());
        LocalDate inicio = LocalDate.of(2026, 10, 5);
        LocalDate fin = LocalDate.of(2026, 10, 9);

        var informe = informes.generarInforme(inicio, fin);
        assertEquals(inicio, informe.getFechaInicio());
        assertEquals(fin, informe.getFechaFin());

        assertThrows(IllegalArgumentException.class, () -> informes.generarInforme(fin, inicio));
    }

    @Test
    void informeIncluyeElHistorialOrdenadoSoloDeTrabajadoresActivos() {
        InformesService informes = new InformesService(new AccesoCentralEnMemoria());
        var informe = informes.generarInforme(
                LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 9));

        var historial = informe.getFichajesPorTrabajador();
        assertFalse(historial.isEmpty());
        assertFalse(historial.containsKey("TRA003"));
        assertTrue(informe.getFichajesCorrectosPorTrabajador().keySet().containsAll(historial.keySet()));

        for (var fichajes : historial.values()) {
            for (int i = 1; i < fichajes.size(); i++) {
                assertFalse(fichajes.get(i).getTimestamp().isBefore(fichajes.get(i - 1).getTimestamp()));
            }
        }
    }
}