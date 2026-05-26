package com.nstrange.saasmonolith.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "invoice_id")
    private Invoice invoice;

    private BigDecimal amount;
    private String currency;

    private String paymentMethod; // e.g., "CREDIT_CARD", "BANK_TRANSFER"
    private String externalTransactionId;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private Instant processedAt;
}
