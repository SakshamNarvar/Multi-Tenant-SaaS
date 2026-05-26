package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.BillingCycle;

import java.math.BigDecimal;

public class PlanRequest {
//    @NotBlank(message = "Plan name is required")
    @JsonProperty("name")
    public String name;

//    @NotBlank(message = "Plan cost is required")
    @JsonProperty("price")
    public BigDecimal price;

//    @NotBlank(message = "Plan frequency is required")
    @JsonProperty("billing_cycle")
    public BillingCycle billingCycle;
}