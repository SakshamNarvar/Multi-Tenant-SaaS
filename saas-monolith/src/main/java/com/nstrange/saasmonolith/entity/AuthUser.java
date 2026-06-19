package com.nstrange.saasmonolith.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class AuthUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password; // Will store the Bcrypt hash

    @Column(name = "plain_password")
    private String plainPassword; // Only for demo

    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private AuthUserRole role;
}

