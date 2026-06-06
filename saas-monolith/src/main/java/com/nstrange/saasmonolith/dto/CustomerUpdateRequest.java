package com.nstrange.saasmonolith.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nstrange.saasmonolith.entity.CustomerType;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CustomerUpdateRequest {

    private String name;

    private String email;

    @JsonProperty("tenant")
    private UUID tenant;

    private CustomerType type;
}

