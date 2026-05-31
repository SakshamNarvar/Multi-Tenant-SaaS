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
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;
    @Column(name = "name")
    private String name;
    @Column(name = "contact_email")
    private String contactEmail;
    @Column(name = "country")
    private String country;
    @Column(name = "timezone")
    private String timezone;
    @Column(name = "default_currency")
    private String defaultCurrency;
    @Column(name = "billing_address")
    private String billingAddress;
    @Column(name = "contact_number")
    private String contactNumber;
    @Column(name = "website")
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
    @Column(name = "is_deleted")
    private Boolean isDeleted = false;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "platform_customer_id")
    private Customer platformCustomerId; // Links the Tenant to their Platform-level billing profile

    public Tenant() {
    }

}
