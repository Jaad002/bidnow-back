package com.daj.backend.infra.security;

import java.time.ZoneId;
import javax.crypto.SecretKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;


@Slf4j
@Service
public class JwtService {

    private final SecretKey signingKey;

    /**
     * La clave llega de fuera (variable JWT_SECRET, en Base64 y de 32 bytes o mas).
     * Si no se define, solo posible en desarrollo, se genera una nueva en cada arranque.
     */
    public JwtService(@Value("${app.jwt.secret:}") String secret) {
        if (secret.isBlank()) {
            log.warn("app.jwt.secret no definida: clave temporal, las sesiones se pierden al reiniciar");
            this.signingKey = Jwts.SIG.HS256.key().build();
        } else {
            this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        }
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();
        SecurityUser securityUser = (SecurityUser) userDetails;
        extraClaims.put("username", securityUser.getUser().getUsername());
        extraClaims.put("id", securityUser.getUser().getId());
        // Solo para que la web ensene el menu de administrador: el permiso se comprueba en cada peticion.
        if (securityUser.isAdmin()) {
            extraClaims.put("admin", true);
        }
        return generateToken(extraClaims, userDetails);
    }

    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && userDetails.isAccountNonLocked() && !isTokenExpired(token)
                && !isOlderThanPassword(token, userDetails);
    }

    /** Cambiar la contraseña cierra las sesiones abiertas, tambien la de quien la haya robado. */
    private boolean isOlderThanPassword(String token, UserDetails userDetails) {
        if (!(userDetails instanceof SecurityUser user) || user.getUser().getPasswordChangedAt() == null) {
            return false;
        }
        // El token guarda la hora sin decimales, asi que se compara en segundos.
        long issuedAt = extractClaim(token, Claims::getIssuedAt).toInstant().getEpochSecond();
        return issuedAt < user.getUser().getPasswordChangedAt().atZone(ZoneId.systemDefault()).toEpochSecond();
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
