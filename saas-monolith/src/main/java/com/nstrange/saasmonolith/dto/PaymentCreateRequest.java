package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.PaymentStatus;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
public class PaymentCreateRequest {
    @JsonProperty("invoice")
    private UUID invoice;

//    @JsonProperty("amount")
//    private BigDecimal amount;

//    @JsonProperty("currency")
//    private String currency;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("external_transaction_id")
    private String externalTransactionId;

//    @JsonProperty("status")
//    private PaymentStatus status;

//    @JsonProperty("processed_at")
//    private Instant processedAt;
}

