package es.deusto.sd.escritorio.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import es.deusto.sd.escritorio.access.AccesoCentral;
import es.deusto.sd.escritorio.dto.UsuarioDTO;
import es.deusto.sd.escritorio.entity.Usuario;

@Service
public class UsuariosService {

    private final AccesoCentral accesoDatos;

    public UsuariosService(AccesoCentral accesoDatos) {
        this.accesoDatos = accesoDatos;
    }

    public boolean altaUsuario(UsuarioDTO usuario) {

        if (!vectorValido(usuario.getVectorBiometrico())) {
            throw new IllegalArgumentException("El vector biométrico debe ser una lista de números separados por comas");
        }

        Optional<Usuario> usuarioExistente = accesoDatos.obtenerUsuario(usuario.getIdTrabajador());

        if (usuarioExistente.isPresent()) {
            return false;
        }

        LocalDateTime fechaAlta = LocalDateTime.now();

        Usuario nuevoUsuario = new Usuario(
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getDni(),
                usuario.getIdTrabajador(),
                usuario.getVectorBiometrico(),
                fechaAlta,
                null,
                true);

        accesoDatos.guardarUsuario(nuevoUsuario);

        return true;
    }

    public boolean bajaUsuario(String idTrabajador) {

        Optional<Usuario> usuarioExis = accesoDatos.obtenerUsuario(idTrabajador);

        if (usuarioExis.isPresent()) {
            Usuario usuario = usuarioExis.get();

            if (usuario.isEstado()) {
                usuario.setEstado(false);
                usuario.setFecBaja(LocalDateTime.now());
                accesoDatos.guardarUsuario(usuario);
            }

            return true;
        }

        return false;
    }

    public boolean modificarUsuario(
            String idTrabajador,
            UsuarioDTO datos) {

        if (!vectorValido(datos.getVectorBiometrico())) {
            throw new IllegalArgumentException("El vector biométrico debe ser una lista de números separados por comas");
        }
        Optional<Usuario> usuarioExis = accesoDatos.obtenerUsuario(idTrabajador);

        if (usuarioExis.isPresent()) {

            Usuario u = usuarioExis.get();

            u.setNombre(datos.getNombre());
            u.setApellidos(datos.getApellidos());
            u.setDni(datos.getDni());
            u.setVectorBiometrico(datos.getVectorBiometrico());

            accesoDatos.guardarUsuario(u);

            return true;
        }

        return false;
    }

    public UsuarioDTO consultarUsuario(String idTrabajador) {

        Optional<Usuario> usuarioExis = accesoDatos.obtenerUsuario(idTrabajador);

        if (usuarioExis.isPresent()) {

            Usuario usuario = usuarioExis.get();

            UsuarioDTO result = new UsuarioDTO(
                    usuario.getNombre(),
                    usuario.getApellidos(),
                    usuario.getDni(),
                    usuario.getIdTrabajador(),
                    usuario.getVectorBiometrico(),
                    usuario.isEstado(),
                    usuario.getFecAlta(),
                    usuario.getFecBaja());

            return result;
        }

        return null;
    }

    public List<UsuarioDTO> consultarUsuarios() {

        Optional<Map<String, Usuario>> usuarios = accesoDatos.obtenerUsuarios();

        if (usuarios.isPresent()) {

            List<UsuarioDTO> resultado = new ArrayList<>();

            for (Usuario usuario : usuarios.get().values()) {

                UsuarioDTO dto = new UsuarioDTO(
                        usuario.getNombre(),
                        usuario.getApellidos(),
                        usuario.getDni(),
                        usuario.getIdTrabajador(),
                        usuario.getVectorBiometrico(),
                        usuario.isEstado(),
                        usuario.getFecAlta(),
                        usuario.getFecBaja());

                resultado.add(dto);
            }

            return resultado;
        }

        return new ArrayList<>();
    }

    public boolean eliminarUsuario(String idTrabajador) {
        Optional<Usuario> usuarioExis = accesoDatos.obtenerUsuario(idTrabajador);

        if (usuarioExis.isPresent()) {
            accesoDatos.eliminarUsuario(idTrabajador);
            return true;
        }
        return false;
    }

    private boolean vectorValido(String vector){
        if(vector == null || vector.isBlank()){
            return false;
        }
        try {
        for (String valor : vector.split(",")) {
            Double.parseDouble(valor.trim());
        }
        return true;
    } catch (NumberFormatException e) {
        return false;
    }
    }
}