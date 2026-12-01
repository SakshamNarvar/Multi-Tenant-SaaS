package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record PaymentCheckoutResponse(UUID id,
                                      @JsonProperty("order_id") String orderId,
                                      @JsonProperty("key_id") String keyId,
                                      long amount,
                                      String currency) {
}
