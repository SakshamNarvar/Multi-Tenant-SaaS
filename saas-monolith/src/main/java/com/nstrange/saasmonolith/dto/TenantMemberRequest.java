package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.entity.TenantRole;
import lombok.Getter;

import java.util.UUID;

@Getter
public class TenantMemberRequest {

    @JsonProperty("auth_user")
    private UUID authUser;

    @JsonProperty("tenant")
    private UUID tenant;

    @JsonProperty("email")
    private String email;

    @JsonProperty("name")
    private String name;

    @JsonProperty("role")
    private TenantRole role;
}

