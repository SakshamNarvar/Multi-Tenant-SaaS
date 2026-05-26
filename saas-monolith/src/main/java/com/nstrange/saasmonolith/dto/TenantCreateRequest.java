package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class TenantCreateRequest {
    @JsonProperty("company_name")
    @NotBlank
    private String companyName;
    @JsonProperty("contact_email")
    @NotBlank
    private String contactEmail;
    @JsonProperty("country")
    @NotBlank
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
}
