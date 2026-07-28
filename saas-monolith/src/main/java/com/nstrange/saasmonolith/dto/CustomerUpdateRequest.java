package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

@Getter
public class CustomerUpdateRequest {

    @JsonProperty("name")
    private String name;

    @JsonProperty("email")
    private String email;
}