package cl.duoc.fronentes.controller;

import cl.duoc.fronentes.dto.Dtos.AuthResponse;
import cl.duoc.fronentes.dto.Dtos.LoginRequest;
import cl.duoc.fronentes.dto.Dtos.RefreshRequest;
import cl.duoc.fronentes.dto.Dtos.RegistroRequest;
import cl.duoc.fronentes.dto.Dtos.UsuarioDto;
import cl.duoc.fronentes.model.Usuario;
import cl.duoc.fronentes.service.AuthService;
import cl.duoc.fronentes.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación", description = "Login, registro, renovación de token (JWT) y datos de la sesión")
public class AuthController {
    private final AuthService auth;
    private final UsuarioService usuarios;

    public AuthController(AuthService auth, UsuarioService usuarios) {
        this.auth = auth;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Devuelve un token de acceso (15 min) y uno de renovación (7 días)")
    public AuthResponse login(@Valid @RequestBody LoginRequest r) {
        return auth.login(r);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente nuevo")
    public UsuarioDto registrar(@Valid @RequestBody RegistroRequest r) {
        return usuarios.registrar(r);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar tokens", description = "Canjea un refresh token válido por un par de tokens nuevo")
    public AuthResponse renovar(@Valid @RequestBody RefreshRequest r) {
        return auth.renovar(r.refreshToken());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Usuario de la sesión actual")
    public UsuarioDto me(@Parameter(hidden = true) @AuthenticationPrincipal Usuario actual) {
        return UsuarioService.aDto(actual);
    }
}
