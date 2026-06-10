package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;

@Getter
@Setter
public class SubscriptionResponse {
    private UUID id;
    @JsonProperty("customer")
    private UUID customer;
    @JsonProperty("plan")
    private UUID plan;
    @JsonProperty("current_cycle_start")
    private Instant currentCycleStart;
    @JsonProperty("current_cycle_end")
    private Instant currentCycleEnd;
    private SubscriptionStatus status;
}

