package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class AuthUserResponse {
    private UUID id;
    private String email;

    @JsonProperty("plain_password")
    private String plainPassword;
}

