package com.flyaway.service;

import com.flyaway.dto.RegisterUserDTO;
import com.flyaway.entity.User;
import com.flyaway.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(RegisterUserDTO dto) {
        // validar campos obligatorios
        if (dto.getFirstName() == null || dto.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (dto.getLastName() == null || dto.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        //validar email con regex
        String email = dto.getEmail().trim();
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!Pattern.matches(emailRegex, email)) {
            throw new IllegalArgumentException("Invalid email format");
        }

        //validar First Name: al menos 1 mayúscula (A-Z)
        String firstName = dto.getFirstName().trim();
        if (!firstName.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("First name must contain at least one uppercase letter (A-Z)");
        }

        //validar Last Name: al menos 1 mayúscula (A-Z)
        String lastName = dto.getLastName().trim();
        if (!lastName.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("Last name must contain at least one uppercase letter (A-Z)");
        }

        //validar contraseña: mínimo 8 caracteres, al menos 1 letra y 1 número
        String password = dto.getPassword();
        if (password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        if (!password.matches(".*[a-zA-Z].*")) {
            throw new IllegalArgumentException("Password must contain at least one letter");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new IllegalArgumentException("Password must contain at least one number");
        }

        //validar email único
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        //crear y guardar usuario
        User user = new User(firstName, lastName, email, password);
        return userRepository.save(user);
    }
}