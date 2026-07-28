package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

import java.util.UUID;

@Getter
public class SubscriptionCreateRequest {

    @JsonProperty("customer")
    private UUID customer;

    @JsonProperty("plan")
    private UUID plan;
}