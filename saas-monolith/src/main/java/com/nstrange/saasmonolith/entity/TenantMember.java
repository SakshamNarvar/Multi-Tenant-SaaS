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
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "auth_user_id")
    private UUID authUserId; // Links to AuthUser now, and Keycloak later!

    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;
    @Column(name = "email")
    private String email;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private TenantRole role;
    @Column(name = "is_active")
    private Boolean isActive = true;
}
