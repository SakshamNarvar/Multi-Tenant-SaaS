package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TenantUpdateRequest {
    @JsonProperty("name")
    private String name;
//    @JsonProperty("contact_email")
//    private String contactEmail;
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
}