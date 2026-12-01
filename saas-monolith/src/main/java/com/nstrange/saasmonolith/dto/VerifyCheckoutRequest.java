package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record VerifyCheckoutRequest(@JsonProperty("razorpay_payment_id") @NotBlank String paymentId,
                                    @JsonProperty("razorpay_signature") @NotBlank String signature) {
}
