package com.flyaway.service;

import com.flyaway.entity.User;
import com.flyaway.repository.UserRepository;
import com.flyaway.security.JwtUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    public String login(String email, String password) {
        //validar campos obligatorios
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        //bscar usuario por email
        User user = userRepository.findByEmail(email.trim());
        if (user == null) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        //validar contraseña
        if (!user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // generar y devolver token JWT
        return jwtUtil.generateToken(user.getId(), user.getEmail());
    }
}