package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.TenantMemberRole;
import lombok.Getter;

//import java.util.UUID;

@Getter
public class TenantMemberUpdateRequest {

    @JsonProperty("email")
    private String email;

    @JsonProperty("name")
    private String name;

    @JsonProperty("role")
    private TenantMemberRole role;
}
