package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class LoginRequestDto {

    @NotBlank(message = "Email is required")
    @JsonProperty("email")
    private String email;
    @NotBlank(message = "Password is required")
    @JsonProperty("password")
    private String password;
}
