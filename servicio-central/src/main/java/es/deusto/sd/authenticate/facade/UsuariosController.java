package es.deusto.sd.authenticate.facade;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.deusto.sd.authenticate.dto.UsuarioDTO;
import es.deusto.sd.authenticate.service.UsuariosService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/usuarios")
@Tag(name = "Usuarios", description = "Datos de los usuarios: guardar, consultar y eliminar (la gestión la hace la aplicación de escritorio)")
public class UsuariosController {

    private final UsuariosService usuariosService;

    public UsuariosController(UsuariosService usuariosService) {
        this.usuariosService = usuariosService;
    }

    @PostMapping
    @Operation(summary = "Guardar un usuario", description = "Guarda el usuario tal y como llega: lo crea si no existe y lo actualiza si ya existe. "
            + "Las reglas del alta, la baja y la modificación las aplica la aplicación de escritorio.", responses = {
                    @ApiResponse(responseCode = "200", description = "Usuario guardado correctamente")
            })
    public ResponseEntity<Void> guardarUsuario(
            @RequestBody UsuarioDTO usuario) {

        usuariosService.guardarUsuario(usuario);

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/{idTrabajador}")
    @Operation(summary = "Consultar un usuario", description = "Obtiene los datos del usuario identificado por idTrabajador.", responses = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado, se devuelven sus datos"),
            @ApiResponse(responseCode = "404", description = "No existe ningún usuario con ese idTrabajador")
    })
    public ResponseEntity<UsuarioDTO> consultarUsuario(
            @Parameter(description = "Identificador del trabajador", example = "TRA001") @PathVariable("idTrabajador") String idTrabajador) {

        UsuarioDTO u = usuariosService.consultarUsuario(idTrabajador);

        if (u != null) {
            return new ResponseEntity<>(u, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping
    @Operation(summary = "Consultar todos los usuarios", description = "Obtiene la lista de usuarios.", responses = {
            @ApiResponse(responseCode = "200", description = "Lista de usuarios (puede estar vacía)")
    })
    public ResponseEntity<List<UsuarioDTO>> consultarUsuarios() {

        List<UsuarioDTO> usuarios = usuariosService.consultarUsuarios();

        return new ResponseEntity<>(usuarios, HttpStatus.OK);
    }

    @DeleteMapping("/{idTrabajador}")
    @Operation(summary = "Eliminar un usuario", description = "Elimina todos los datos del usuario identificado por idTrabajador: "
            + "sus datos personales y todos sus fichajes.", responses = {
                    @ApiResponse(responseCode = "204", description = "Usuario y todos sus datos eliminados correctamente"),
                    @ApiResponse(responseCode = "404", description = "No existe ningún usuario con ese idTrabajador")
            })
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "Identificador del trabajador", example = "TRA001") @PathVariable("idTrabajador") String idTrabajador) {

        boolean resultado = usuariosService.eliminarUsuario(idTrabajador);

        if (resultado) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
