package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.TenantMemberRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class TenantMemberCreateRequest {

    @NotBlank(message = "Email is required")
    @Email
    @JsonProperty("email")
    private String email;

    @NotBlank(message = "Name is required")
    @JsonProperty("name")
    private String name;

    @NotBlank(message = "Role is required")
    @JsonProperty("role")
    private TenantMemberRole role;
}