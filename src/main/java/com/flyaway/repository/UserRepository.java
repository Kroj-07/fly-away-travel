package com.flyaway.repository;

import com.flyaway.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    // Buscar usuario por email exacto (para login)
    User findByEmail(String email);

    // Verificar si existe un email (para evitar duplicados)
    boolean existsByEmail(String email);
}