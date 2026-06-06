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

    private UUID tenant;

    private String email;

    private String name;

    private TenantRole role;
}

