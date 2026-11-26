package cl.duoc.fronentes.controller;

import cl.duoc.fronentes.dto.Dtos.PerfilRequest;
import cl.duoc.fronentes.dto.Dtos.UsuarioDto;
import cl.duoc.fronentes.dto.Dtos.UsuarioRequest;
import cl.duoc.fronentes.model.Usuario;
import cl.duoc.fronentes.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuarios", description = "Gestión de usuarios sólo ADMIN (excepto /me)")
public class UsuarioController {
    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar mi perfil (cualquier usuario autenticado)")
    public UsuarioDto actualizarPerfil(@Parameter(hidden = true) @AuthenticationPrincipal Usuario actual,
                                       @Valid @RequestBody PerfilRequest r) {
        return servicio.actualizarPerfil(actual, r);
    }

    @GetMapping
    @Operation(summary = "Listar usuarios (ADMIN)")
    public List<UsuarioDto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario (ADMIN)")
    public UsuarioDto obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear usuario (ADMIN)")
    public UsuarioDto crear(@Valid @RequestBody UsuarioRequest r) {
        return servicio.crear(r);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario (ADMIN)", description = "Si 'contrasena' viene vacía no se cambia")
    public UsuarioDto actualizar(@PathVariable String id, @Valid @RequestBody UsuarioRequest r) {
        return servicio.actualizar(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar usuario (ADMIN)")
    public void eliminar(@PathVariable String id, @Parameter(hidden = true) @AuthenticationPrincipal Usuario actual) {
        servicio.eliminar(id, actual);
    }
}
