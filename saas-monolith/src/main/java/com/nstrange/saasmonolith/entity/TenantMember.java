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
    @Column(nullable = false, updatable = false)
    private UUID id;

    @OneToOne
    private AuthUser authUser; // Links to AuthUser now, and Keycloak later!

    @ManyToOne
    @JoinColumn(name = "tenant")
    private Tenant tenant;

    private String email;

    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private TenantRole role;

    @Column(name = "is_active")
    private Boolean isActive = true;
}
