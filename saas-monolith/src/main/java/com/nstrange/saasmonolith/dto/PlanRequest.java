package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class PlanRequest {

    @NotBlank
    @Max(100) @Min(1)
    @JsonProperty("name")
    private String name;

    @NotBlank
    @JsonProperty("price")
    private BigDecimal price;

    @NotBlank
    @JsonProperty("billing_cycle")
    private String billingCycle;
}