package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class RenewJwtRequestDto {

    @JsonProperty("refresh_token")
    public UUID refreshToken;
}