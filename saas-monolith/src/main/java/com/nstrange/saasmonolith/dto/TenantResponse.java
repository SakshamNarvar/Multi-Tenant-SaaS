package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.TenantStatus;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Setter
public class TenantResponse {
    @JsonProperty("id")
    private UUID id;
    @JsonProperty("company_name")
    private String companyName;
    @JsonProperty("contact_email")
    private String contactEmail;
    @JsonProperty("country")
    private String country;
    @JsonProperty("timezone")
    private String timezone;
    @JsonProperty("default_currency")
    private String defaultCurrency;
    @JsonProperty("billing_address")
    private String billingAddress;
    @JsonProperty("contact_number")
    private String contactNumber;
    @JsonProperty("company_website")
    private String companyWebsite;
    @JsonProperty("email_domain")
    private String emailDomain;
    @JsonProperty("company_logo_url")
    private String companyLogoUrl;
    @JsonProperty("tenant_status")
    private TenantStatus tenantStatus;
    @JsonProperty("onboarding_date")
    private Instant onboardingDate;
    @JsonProperty("is_deleted")
    private Boolean isDeleted;
}
