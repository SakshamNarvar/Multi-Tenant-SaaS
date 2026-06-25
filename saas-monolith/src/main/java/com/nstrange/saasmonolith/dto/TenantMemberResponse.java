package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.TenantMemberRole;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TenantMemberResponse {

    @JsonProperty("id")
    private UUID id;

    @JsonProperty("auth_user")
    private UUID authUser;

    @JsonProperty("tenant")
    private UUID tenant;

    @JsonProperty("email")
    private String email;

    @JsonProperty("name")
    private String name;

    @JsonProperty("role")
    private TenantMemberRole role;

    @JsonProperty("is_active")
    private Boolean isActive;
}