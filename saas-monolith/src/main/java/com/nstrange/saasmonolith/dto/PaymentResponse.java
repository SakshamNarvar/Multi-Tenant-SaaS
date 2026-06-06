package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.PaymentStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class PaymentResponse {
    private UUID id;

    @JsonProperty("invoice_id")
    private UUID invoiceId;

    private BigDecimal amount;

    private String currency;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("external_transaction_id")
    private String externalTransactionId;

    private PaymentStatus status;

    @JsonProperty("processed_at")
    private Instant processedAt;
}

