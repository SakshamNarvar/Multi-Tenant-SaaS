package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class SubscriptionUpdateRequest {

    @JsonProperty("plan")
    private UUID plan;

    @JsonProperty("status")
    private SubscriptionStatus status;
}