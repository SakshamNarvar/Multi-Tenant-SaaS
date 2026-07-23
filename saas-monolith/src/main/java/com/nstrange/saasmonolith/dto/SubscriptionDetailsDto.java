package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;
import lombok.Setter;

import java.time.Instant;

@Setter
public class SubscriptionDetailsDto {

    @JsonProperty("customer_email")
    String CustomerEmail;
    @JsonProperty("plan_name")
    String PlanName;
    @JsonProperty("plan_price")
    String PlanPrice;
    @JsonProperty("plan_currency")
    String PlanCurrency;
    @JsonProperty("billing_cycle")
    String BillingCycle;
    @JsonProperty("subscription_end_date")
    Instant SubscriptionEndDate;
    @JsonProperty("subscription_status")
    SubscriptionStatus subscriptionStatus;
}