package cl.duoc.fronentes.security;

import cl.duoc.fronentes.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Genera y valida tokens JWT firmados (HS256). Hay dos tipos: "access" (corto) y "refresh" (largo). */
@Service
public class JwtService {
    public static final String ACCESO = "access";
    public static final String RENOVACION = "refresh";

    private final SecretKey clave;
    private final long accesoMs;
    private final long renovacionMs;

    public JwtService(@Value("${app.jwt.secret}") String secreto,
                      @Value("${app.jwt.access-minutos}") long accesoMinutos,
                      @Value("${app.jwt.refresh-dias}") long renovacionDias) {
        this.clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
        this.accesoMs = Duration.ofMinutes(accesoMinutos).toMillis();
        this.renovacionMs = Duration.ofDays(renovacionDias).toMillis();
    }

    public String generarAcceso(Usuario u) {
        return generar(u, ACCESO, accesoMs);
    }

    public String generarRenovacion(Usuario u) {
        return generar(u, RENOVACION, renovacionMs);
    }

    private String generar(Usuario u, String tipo, long duracionMs) {
        long ahora = System.currentTimeMillis();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(u.getId())
                .claim("rol", u.getRol().valor())
                .claim("tipo", tipo)
                .issuedAt(new Date(ahora))
                .expiration(new Date(ahora + duracionMs))
                .signWith(clave)
                .compact();
    }

    /** Verifica firma, expiración y tipo. Lanza JwtException si algo falla. */
    public Claims validar(String token, String tipoEsperado) {
        Claims claims = Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
        if (!tipoEsperado.equals(claims.get("tipo", String.class))) {
            throw new JwtException("Tipo de token inválido");
        }
        return claims;
    }
}
