package com.nstrange.saasmonolith.repository;

import com.nstrange.saasmonolith.entity.AuthUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuthUserRepo extends JpaRepository<AuthUser, UUID> {
    Optional<AuthUser> findByEmail(String email);

    boolean existsByEmail(String email);

    AuthUser findAuthUserById(UUID id);

    AuthUser findAuthUserByEmail(String email);
}