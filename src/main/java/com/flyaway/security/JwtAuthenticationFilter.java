package com.flyaway.security;

import com.auth0.jwt.exceptions.JWTVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        //rutas publicas que no necesitan token
        if (path.startsWith("/auth/") ||
                path.startsWith("/users/register") ||
                path.startsWith("/cleanup") ||
                path.equals("/flights/create") ||
                path.equals("/flights/create-many") ||
                path.startsWith("/flights/") && request.getMethod().equals("GET") && !path.equals("/flights/search") ||
                path.contains("/h2-console") ||
                path.startsWith("/actuator")) {
            filterChain.doFilter(request, response);
            return;
        }
        //para cualquier otra ruta, exigimos token
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid Authorization header");
            return;
        }

        String token = authHeader.substring(7); // Quitar "Bearer "

        try {
            String userId = jwtUtil.validateTokenAndGetUserId(token);
            String email = jwtUtil.getEmailFromToken(token);

            // Crear autenticación y guardarla en el contexto
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Guardar datos extra para que los controladores los usen
            request.setAttribute("userId", userId);
            request.setAttribute("userEmail", email);

            filterChain.doFilter(request, response);
        } catch (JWTVerificationException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or expired token");
        }
    }
}