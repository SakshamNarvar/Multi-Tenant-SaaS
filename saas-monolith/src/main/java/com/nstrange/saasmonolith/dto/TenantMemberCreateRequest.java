package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.TenantMemberRole;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

//import java.util.UUID;

@Getter
public class TenantMemberCreateRequest {

//    @JsonProperty("auth_user")
//    private UUID authUser;

//    @JsonProperty("tenant")
//    private UUID tenant;

    @NotBlank(message = "Email is required")
    @JsonProperty("email")
    private String email;

    @NotBlank(message = "Name is required")
    @JsonProperty("name")
    private String name;

    @NotBlank(message = "Role is required")
    @JsonProperty("role")
    private TenantMemberRole role;
}