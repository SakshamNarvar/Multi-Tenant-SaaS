package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AuthUserRequest {

    @JsonProperty("email")
    private String email;

    @JsonProperty("password")
    private String password;
}