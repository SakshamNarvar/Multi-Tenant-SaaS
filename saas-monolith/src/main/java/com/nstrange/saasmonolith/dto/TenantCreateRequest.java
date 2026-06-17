package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
//import lombok.Setter;

@Getter
public class TenantCreateRequest {

    @NotBlank
    @JsonProperty("name")
    private String name;
    @NotBlank
    @JsonProperty("contact_email")
    private String contactEmail;
    @NotBlank
    @JsonProperty("country")
    private String country;
    @NotBlank
    @JsonProperty("timezone")
    private String timezone;
    @NotBlank
    @JsonProperty("currency")
    private String currency;
    @NotBlank
    @JsonProperty("billing_address")
    private String billingAddress;
    @NotBlank
    @JsonProperty("contact_number")
    private String contactNumber;
    @NotBlank
    @JsonProperty("website")
    private String website;
    @NotBlank
    @JsonProperty("email_domain")
    private String emailDomain;
}
