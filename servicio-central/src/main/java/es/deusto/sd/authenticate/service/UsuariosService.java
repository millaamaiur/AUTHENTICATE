package es.deusto.sd.authenticate.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import es.deusto.sd.authenticate.access.AccesoDatosCentral;
import es.deusto.sd.authenticate.dto.UsuarioDTO;
import es.deusto.sd.authenticate.entity.Usuario;

/**
 * Acceso a los usuarios para la aplicación de escritorio. Las reglas de la gestión de
 * usuarios (alta, baja, modificación, eliminado) viven en la aplicación de escritorio:
 * aquí solo se guardan, consultan y eliminan los datos en el almacenamiento.
 */
@Service
public class UsuariosService {

    private final AccesoDatosCentral accesoDatos;

    public UsuariosService(AccesoDatosCentral accesoDatos) {
        this.accesoDatos = accesoDatos;
    }

    /** Guarda el usuario tal y como llega: lo crea si no existe y lo actualiza si existe. */
    public void guardarUsuario(UsuarioDTO dto) {
        accesoDatos.guardarUsuario(new Usuario(
                dto.getNombre(),
                dto.getApellidos(),
                dto.getDni(),
                dto.getIdTrabajador(),
                dto.getVectorBiometrico(),
                dto.getFecAlta(),
                dto.getFecBaja(),
                Boolean.TRUE.equals(dto.getEstado())));
    }

    public UsuarioDTO consultarUsuario(String idTrabajador) {
        Optional<Usuario> usuario = accesoDatos.obtenerUsuario(idTrabajador);
        return usuario.map(this::aDTO).orElse(null);
    }

    public List<UsuarioDTO> consultarUsuarios() {
        List<UsuarioDTO> resultado = new ArrayList<>();
        for (Usuario usuario : accesoDatos.obtenerUsuarios().orElse(new java.util.LinkedHashMap<>()).values()) {
            resultado.add(aDTO(usuario));
        }
        return resultado;
    }

    /** Elimina el usuario y todos sus fichajes (lo hace el almacenamiento). */
    public boolean eliminarUsuario(String idTrabajador) {
        if (accesoDatos.obtenerUsuario(idTrabajador).isEmpty()) {
            return false;
        }
        accesoDatos.eliminarUsuario(idTrabajador);
        return true;
    }

    private UsuarioDTO aDTO(Usuario usuario) {
        return new UsuarioDTO(
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getDni(),
                usuario.getIdTrabajador(),
                usuario.getVectorBiometrico(),
                usuario.isEstado(),
                usuario.getFecAlta(),
                usuario.getFecBaja());
    }
}
