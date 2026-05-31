package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.BillingCycle;
import com.nstrange.saasmonolith.entity.Plan;

import java.math.BigDecimal;
import java.util.UUID;

public class PlanResponse {
    @JsonProperty("id")
    public UUID id;

    @JsonProperty("name")
    public String name;

    @JsonProperty("price")
    public BigDecimal price;

    @JsonProperty("billing_cycle")
    public BillingCycle billingCycle;

    @JsonProperty("is_archived")
    public Boolean isArchived;

    @JsonProperty("tenant_id")
    public UUID tenantId; // Null if it's a Platform plan. Populated if it's a
}
