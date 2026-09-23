package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Setter;

import java.util.UUID;

@Setter
public class JwtResponseDto {

    @JsonProperty("access_token")
    private String accessToken;

    @JsonProperty("refresh_token")
    private UUID refreshToken;

    @JsonProperty("user_email")
    private String userEmail;

    @JsonProperty("role")
    private String role;
}