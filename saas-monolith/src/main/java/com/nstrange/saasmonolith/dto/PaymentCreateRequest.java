package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
//import com.nstrange.saasmonolith.entity.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

//import java.math.BigDecimal;
//import java.time.Instant;
import java.util.UUID;

@Getter
public class PaymentCreateRequest {
    @NotBlank(message = "Invoice id is required")
    @JsonProperty("invoice")
    private UUID invoice;

    @NotBlank(message = "Payment method is required")
    @JsonProperty("payment_method")
    private String paymentMethod;

    @NotBlank(message = "external_transaction_id is required")
    @JsonProperty("external_transaction_id")
    private String externalTransactionId;
}