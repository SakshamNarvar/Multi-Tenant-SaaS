package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.BillingCycle;
//import com.nstrange.saasmonolith.entity.Plan;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Setter
public class PlanResponse {
    @JsonProperty("id")
    private UUID id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("billing_cycle")
    private BillingCycle billingCycle;

    @JsonProperty("is_archived")
    private Boolean isArchived;

    @JsonProperty("created_at")
    private Instant createdAt;

    @JsonProperty("tenant")
    private UUID tenant; // Null if it's a Platform plan. Populated if it's a Tenant's plan for their end-users.
}
