package es.deusto.sd.escritorio.access;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

import es.deusto.sd.escritorio.dto.FichajeDTO;
import es.deusto.sd.escritorio.dto.UsuarioDTO;
import es.deusto.sd.escritorio.entity.Usuario;

/**
 * Acceso a los datos de la aplicación de escritorio. No guarda nada: todas las
 * operaciones se hacen por REST contra el servicio central.
 */
@Repository
public class AccesoCentral {

    private final RestClient restClient;

    public AccesoCentral(@Value("${central.url}") String urlCentral) {
        this.restClient = RestClient.create(urlCentral);
    }

    // ------------------------------------------------------------------
    // USUARIOS
    // ------------------------------------------------------------------

    /** Guarda el usuario en el central: lo crea si no existe y lo actualiza si ya existe. */
    public void guardarUsuario(Usuario usuario) {
        restClient.post()
                .uri("/usuarios")
                .body(usuarioADTO(usuario))
                .retrieve()
                .toBodilessEntity();
    }

    public void eliminarUsuario(String idTrabajador) {
        // El 404 (usuario inexistente) no es un error aquí: el service ya lo ha comprobado
        restClient.delete()
                .uri("/usuarios/{idTrabajador}", idTrabajador)
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> {
                })
                .toBodilessEntity();
    }

    public Optional<Usuario> obtenerUsuario(String idTrabajador) {
        UsuarioDTO dto = restClient.get()
                .uri("/usuarios/{idTrabajador}", idTrabajador)
                .exchange((request, response) -> {
                    if (response.getStatusCode().value() == 404) {
                        return null;
                    }
                    return response.bodyTo(UsuarioDTO.class);
                });
        return Optional.ofNullable(dto).map(this::dtoAUsuario);
    }

    public Optional<Map<String, Usuario>> obtenerUsuarios() {
        List<UsuarioDTO> lista = restClient.get()
                .uri("/usuarios")
                .retrieve()
                .body(new ParameterizedTypeReference<List<UsuarioDTO>>() {
                });

        Map<String, Usuario> usuarios = new LinkedHashMap<>();
        if (lista != null) {
            for (UsuarioDTO dto : lista) {
                usuarios.put(dto.getIdTrabajador(), dtoAUsuario(dto));
            }
        }
        return Optional.of(usuarios);
    }

    // ------------------------------------------------------------------
    // FICHAJES (solo consulta: los fichajes los registra el central)
    // ------------------------------------------------------------------

    public List<FichajeDTO> obtenerFichajesEntre(LocalDate inicio, LocalDate fin) {
        List<FichajeDTO> lista = restClient.get()
                .uri("/fichajes?inicio={inicio}&fin={fin}", inicio, fin)
                .retrieve()
                .body(new ParameterizedTypeReference<List<FichajeDTO>>() {
                });
        return lista == null ? List.of() : lista;
    }

    // ------------------------------------------------------------------
    // CONVERSIONES entidad <-> DTO del central
    // ------------------------------------------------------------------

    private UsuarioDTO usuarioADTO(Usuario u) {
        return new UsuarioDTO(u.getNombre(), u.getApellidos(), u.getDni(), u.getIdTrabajador(),
                u.getVectorBiometrico(), u.isEstado(), u.getFecAlta(), u.getFecBaja());
    }

    private Usuario dtoAUsuario(UsuarioDTO dto) {
        return new Usuario(dto.getNombre(), dto.getApellidos(), dto.getDni(), dto.getIdTrabajador(),
                dto.getVectorBiometrico(), dto.getFecAlta(), dto.getFecBaja(),
                Boolean.TRUE.equals(dto.getEstado()));
    }
}
