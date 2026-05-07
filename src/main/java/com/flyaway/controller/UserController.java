package com.flyaway.controller;

import com.flyaway.dto.NewIdDTO;
import com.flyaway.dto.RegisterUserDTO;
import com.flyaway.entity.User;
import com.flyaway.repository.UserRepository;
import com.flyaway.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    // POST /users/register - SIN PROTECCION
    @PostMapping("/register")
    public ResponseEntity<NewIdDTO> register(@RequestBody RegisterUserDTO newUser) {
        User user = userService.register(newUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new NewIdDTO(user.getId()));
    }

    // GET /users/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        user.setPassword(null);
        return ResponseEntity.ok(user);
    }
}