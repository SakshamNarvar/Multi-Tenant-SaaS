package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
public class AuthUserRequest {

    @NotBlank
    @Email
    @JsonProperty("email")
    private String email;

    @NotBlank
    @Min(value = 8, message = "Password must be at least 8 characters long")
    @Max(value = 64, message = "Password cannot be more than 64 characters long")
    @JsonProperty("password")
    private String password;
}