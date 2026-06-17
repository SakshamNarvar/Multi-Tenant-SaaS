package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.InvoiceStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class InvoiceResponse {
    @JsonProperty("id")
    private UUID id;

    @JsonProperty("customer")
    private UUID customer;

    @JsonProperty("subscription")
    private UUID subscription;

    @JsonProperty("amount_due")
    private BigDecimal amountDue;

    @JsonProperty("amount_paid")
    private BigDecimal amountPaid;

    @JsonProperty("currency")
    private String currency;

    @JsonProperty("status")
    private InvoiceStatus status;

    @JsonProperty("due_date")
    private Instant dueDate;

    @JsonProperty("paid_at")
    private Instant paidAt;

    @JsonProperty("invoice_pdf_url")
    private String invoicePdfUrl;

    @JsonProperty("attempt_count")
    private Integer attemptCount;
}

