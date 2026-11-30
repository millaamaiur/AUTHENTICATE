package es.deusto.sd.authenticate;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import es.deusto.sd.authenticate.dto.FichajeDTO;
import es.deusto.sd.authenticate.entity.Usuario;
import es.deusto.sd.authenticate.service.FichajesService;

class BajaUsuarioTests {

    @Test
    void usuarioDeBajaNoPuedeFichar() {
        AccesoDatosEnMemoria acceso = new AccesoDatosEnMemoria();
        FichajesService fichajes = new FichajesService(acceso);
        Usuario usuario = acceso.obtenerUsuario("TRA001").orElseThrow();

        // La baja la hace la aplicación de escritorio; aquí solo se simula su resultado.
        LocalDateTime fechaBaja = LocalDateTime.of(2026, 10, 10, 12, 0);
        usuario.setEstado(false);
        usuario.setFecBaja(fechaBaja);

        assertFalse(fichajes.registrarFichaje(new FichajeDTO(
                "TRA001", "ED01", "PU01", fechaBaja.plusDays(1))));
        assertFalse(fichajes.registrarFichaje(new FichajeDTO(
                "NO-EXISTE", "ED01", "PU01", fechaBaja.plusDays(1))));
    }
}
