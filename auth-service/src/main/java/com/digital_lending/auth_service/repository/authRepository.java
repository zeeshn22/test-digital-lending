package com.digital_lending.auth_service.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digital_lending.auth_service.entity.AuthUser;

public interface authRepository extends JpaRepository<AuthUser, Long> {
    Optional<AuthUser> findByUsername(String username);
}
