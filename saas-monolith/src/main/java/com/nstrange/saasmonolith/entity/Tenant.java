package com.nstrange.saasmonolith.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Tenant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    private String name;

    @Column(name = "contact_email")
    private String contactEmail;

    private String country;

    private String timezone;

    private String currency;

    @Column(name = "billing_address")
    private String billingAddress;

    @Column(name = "contact_number")
    private String contactNumber;

    private String website;

    @Column(name = "email_domain")
    private String emailDomain;

    @Column(name = "logo_url")
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private TenantStatus status;

    @Column(name = "onboarding_date")
    private Instant onboardingDate;

    public Tenant() {
    }

}
