package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.BillingCycle;

import java.math.BigDecimal;
import java.util.UUID;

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

// Optional. If provided, this plan will be associated with the specified tenant. If null, it will be a platform-level plan.
    @JsonProperty("tenant_id")
    public UUID tenantId;
}