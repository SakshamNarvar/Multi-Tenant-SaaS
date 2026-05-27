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
    @Column(name = "id")
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "email", nullable = false)
    private String email;

    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private Tenant tenant; // Null if it's a Platform customer (a Tenant). Populated if it's an end-user of a Tenant.

    public Customer() {}
}
