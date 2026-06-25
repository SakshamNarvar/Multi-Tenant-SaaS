package com.nstrange.saasmonolith.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tenant", nullable = false)
    private Tenant tenant; // Always populated. If PLATFORM_USER, this is the Tenant itself. If END_USER, this is the Tenant they belong to.

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false) // Added nullable = false here too for safety
    private CustomerType type;

    @Column(name = "is_active")
    private Boolean isActive = true; // Default to true

    public Customer() {}
}