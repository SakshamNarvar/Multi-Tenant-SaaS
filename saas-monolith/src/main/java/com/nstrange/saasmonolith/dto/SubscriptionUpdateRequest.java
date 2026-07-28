package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;

@Getter
@Setter
public class SubscriptionUpdateRequest {

    @JsonProperty("plan")
    private UUID plan;

    @JsonProperty("status")
    private SubscriptionStatus status;
}