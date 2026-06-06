package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
public class TenantCreateRequest {

    @NotBlank
    private String name;
    @NotBlank
    @JsonProperty("contact_email")
    private String contactEmail;
    @NotBlank
    private String country;
    @NotBlank
    private String timezone;
    @NotBlank
    private String currency;
    @NotBlank
    @JsonProperty("billing_address")
    private String billingAddress;
    @NotBlank
    @JsonProperty("contact_number")
    private String contactNumber;
    @NotBlank
    private String website;
    @NotBlank
    @JsonProperty("email_domain")
    private String emailDomain;
}
