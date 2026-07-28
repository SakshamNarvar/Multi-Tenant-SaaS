package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;
import lombok.Setter;

import java.time.Instant;

@Setter
public class SubscriptionDetailsDto {

    @JsonProperty("customer_email")
    private String CustomerEmail;

    @JsonProperty("plan_name")
    private String PlanName;

    @JsonProperty("plan_price")
    private String PlanPrice;

    @JsonProperty("plan_currency")
    private String PlanCurrency;

    @JsonProperty("billing_cycle")
    private String BillingCycle;

    @JsonProperty("subscription_end_date")
    private Instant SubscriptionEndDate;

    @JsonProperty("subscription_status")
    private SubscriptionStatus subscriptionStatus;
}