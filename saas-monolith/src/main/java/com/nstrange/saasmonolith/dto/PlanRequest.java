package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
//import com.nstrange.saasmonolith.entity.BillingCycle;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class PlanRequest {

    @JsonProperty("name")
    private String name;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("billing_cycle")
//    private BillingCycle billingCycle;
    private String billingCycle;
}