package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class TenantCreateRequest {

    @NotBlank
    @Size(max = 100)
    @JsonProperty("name")
    private String name;

    @NotBlank
    @Email
    @JsonProperty("contact_email")
    private String contactEmail;

    @NotBlank
    @Size(min = 3, max = 3)
    @JsonProperty("country")
    private String country;

    @NotBlank
    @Size(min = 5, max = 5)
    @JsonProperty("timezone")
    private String timezone;

    @NotBlank
    @Size(min = 3, max = 3)
    @JsonProperty("currency")
    private String currency;

    @NotBlank @JsonProperty("billing_address")
    private String billingAddress;

    @NotBlank
    @JsonProperty("contact_number")
    private String contactNumber;

    @NotBlank @JsonProperty("website")
    private String website;

    @NotBlank @JsonProperty("email_domain")
    private String emailDomain;
}