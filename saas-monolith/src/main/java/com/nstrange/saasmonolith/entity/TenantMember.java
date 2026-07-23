package com.nstrange.saasmonolith.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class TenantMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "auth_user")
    private AuthUser authUser; // Links to AuthUser now, and Keycloak later!

    @ManyToOne
    @JoinColumn(name = "tenant")
    private Tenant tenant;

    @Column(name = "email", unique = true)
    private String email;

    @Column(name = "name")
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private TenantMemberRole role;

    @Column(name = "is_active")
    private Boolean isActive = true;
}