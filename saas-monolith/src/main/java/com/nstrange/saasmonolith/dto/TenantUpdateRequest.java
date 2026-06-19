package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.TenantStatus;
//import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
//import java.util.UUID;

@Getter
@Setter
public class TenantUpdateRequest {
    @JsonProperty("name")
    private String name;
    @JsonProperty("contact_email")
    private String contactEmail;
    @JsonProperty("country")
    private String country;
    @JsonProperty("timezone")
    private String timezone;
    @JsonProperty("currency")
    private String currency;
    @JsonProperty("billing_address")
    private String billingAddress;
    @JsonProperty("contact_number")
    private String contactNumber;
    @JsonProperty("website")
    private String website;
    @JsonProperty("email_domain")
    private String emailDomain;
    @JsonProperty("logo_url")
    private String logoUrl;
    @JsonProperty("status")
    private TenantStatus status;
    @JsonProperty("onboarding_date")
    private Instant onboardingDate;
}
