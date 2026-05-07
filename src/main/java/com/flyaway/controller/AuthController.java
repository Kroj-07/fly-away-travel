package com.flyaway.controller;

import com.flyaway.dto.AuthTokenDTO;
import com.flyaway.dto.LoginDTO;
import com.flyaway.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /auth/login - SIN PROTECCIÓN (público)
    @PostMapping("/login")
    public ResponseEntity<AuthTokenDTO> login(@RequestBody LoginDTO login) {
        String token = authService.login(login.getEmail(), login.getPassword());
        return ResponseEntity.ok(new AuthTokenDTO(token));
    }
}