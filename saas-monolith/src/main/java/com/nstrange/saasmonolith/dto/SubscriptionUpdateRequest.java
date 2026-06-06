package com.nstrange.saasmonolith.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;
@Getter
@Setter
public class SubscriptionUpdateRequest {
    @JsonProperty("plan_id")
    private UUID planId;
    private SubscriptionStatus status;
}
