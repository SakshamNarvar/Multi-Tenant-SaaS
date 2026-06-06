package com.nstrange.saasmonolith.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "invoice")
    private Invoice invoice;

    private BigDecimal amount;

    private String currency;

    @Column(name = "payment_method")
    private String paymentMethod; // e.g., "CREDIT_CARD", "BANK_TRANSFER"

    @Column(name = "external_transaction_id")
    private String externalTransactionId;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    @Column(name = "processed_at")
    private Instant processedAt;
}
