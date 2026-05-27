package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.UUID;

@Getter
public class SubscriptionCreateRequest {
    @JsonProperty("tenant_id")
    private UUID tenant_id;
    @JsonProperty("plan_id")
    private UUID plan_id;
}
