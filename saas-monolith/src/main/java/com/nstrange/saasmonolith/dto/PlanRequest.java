package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.BillingCycle;

import java.math.BigDecimal;
import java.util.UUID;

public class PlanRequest {
    @JsonProperty("name")
    public String name;

    @JsonProperty("price")
    public BigDecimal price;

    @JsonProperty("billing_cycle")
    public BillingCycle billingCycle;
}