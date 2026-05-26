package com.nstrange.saasmonolith.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;

    @ManyToOne
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    private BigDecimal amountDue;
    private BigDecimal amountPaid;
    private String currency;

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status;

    private Instant dueDate;
    private Instant paidAt;
    private String invoicePdfUrl;
}
