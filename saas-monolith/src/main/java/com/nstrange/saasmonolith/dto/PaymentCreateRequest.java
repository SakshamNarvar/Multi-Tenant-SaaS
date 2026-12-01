package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.UUID;

@Getter
public class PaymentCreateRequest {

    @NotNull(message = "Invoice id is required")
    @JsonProperty("invoice")
    private UUID invoice;

}
