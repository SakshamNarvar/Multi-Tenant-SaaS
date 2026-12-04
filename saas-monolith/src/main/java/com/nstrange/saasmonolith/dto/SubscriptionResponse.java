package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class SubscriptionResponse {

    @JsonProperty("id")
    private UUID id;

    @JsonProperty("customer")
    private UUID customer;

    @JsonProperty("customer_name")
    private String customerName;

    @JsonProperty("plan")
    private UUID plan;

    @JsonProperty("plan_name")
    private String planName;

    @JsonProperty("current_cycle_start")
    private Instant currentCycleStart;

    @JsonProperty("current_cycle_end")
    private Instant currentCycleEnd;

    @JsonProperty("status")
    private SubscriptionStatus status;
}
