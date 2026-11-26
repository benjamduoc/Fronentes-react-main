package cl.duoc.fronentes.service;

import cl.duoc.fronentes.dto.Dtos.AuthResponse;
import cl.duoc.fronentes.dto.Dtos.LoginRequest;
import cl.duoc.fronentes.model.Usuario;
import cl.duoc.fronentes.repository.UsuarioRepository;
import cl.duoc.fronentes.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        Usuario u = usuarios.findByCorreoIgnoreCase(r.correo().trim())
                .filter(x -> encoder.matches(r.contrasena(), x.getContrasena()))
                .orElseThrow(() -> new BadCredentialsException("Correo o contraseña incorrectos"));
        return respuesta(u);
    }

    /** Canjea un refresh token válido por un par nuevo (rotación). */
    @Transactional(readOnly = true)
    public AuthResponse renovar(String refreshToken) {
        try {
            String id = jwt.validar(refreshToken, JwtService.RENOVACION).getSubject();
            Usuario u = usuarios.findById(id).orElseThrow(() -> new BadCredentialsException("Sesión expirada"));
            return respuesta(u);
        } catch (JwtException | IllegalArgumentException e) {
            throw new BadCredentialsException("Sesión expirada");
        }
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generarAcceso(u), jwt.generarRenovacion(u), UsuarioService.aDto(u));
    }
}
