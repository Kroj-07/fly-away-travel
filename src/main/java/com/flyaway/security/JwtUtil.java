package com.flyaway.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

    // iria en application.properties
    // El tester NO sabe este secreto. Lo usamos para FIRMAR nuestros tokens.
    private static final String SECRET = "FlyAwaySecretKey2026!";
    private static final long EXPIRATION_MS = 86400000; // 24 horas

    private final Algorithm algorithm;

    public JwtUtil() {
        this.algorithm = Algorithm.HMAC256(SECRET);
    }

    /**
     * Genera un token JWT para un usuario
     * @param userId El ID del usuario
     * @param email El email del usuario
     * @return Token JWT firmado
     */
    public String generateToken(String userId, String email) {
        return JWT.create()
                .withSubject(userId)              // Identificador del usuario
                .withClaim("email", email)        // Claim personalizado
                .withIssuedAt(new Date())         // Fecha de emisión
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_MS)) // Expiración
                .sign(algorithm);                 // Firmar con HMAC256
    }

    /**
     * Valida un token y extrae el userId
     * @param token El token JWT a validar
     * @return El userId (subject) del token
     * @throws JWTVerificationException si el token es inválido o expiró
     */
    public String validateTokenAndGetUserId(String token) {
        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT jwt = verifier.verify(token); // Lanza excepción si es inválido
        return jwt.getSubject();
    }

    //Extrae el email del token

    public String getEmailFromToken(String token) {
        JWTVerifier verifier = JWT.require(algorithm).build();
        DecodedJWT jwt = verifier.verify(token);
        return jwt.getClaim("email").asString();
    }
}