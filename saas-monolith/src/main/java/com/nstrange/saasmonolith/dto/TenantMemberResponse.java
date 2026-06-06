package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.TenantRole;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class TenantMemberResponse {
    private UUID id;

    @JsonProperty("auth_user")
    private UUID authUser;

    @JsonProperty("tenant")
    private UUID tenant;

    private String email;

    private String name;

    private TenantRole role;

    @JsonProperty("is_active")
    private Boolean isActive;
}

