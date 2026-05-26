package com.nstrange.saasmonolith.dto;

import com.nstrange.saasmonolith.entity.TenantRole;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Setter;

import java.util.UUID;

@Setter
public class FirstUserCreatedDto {
    private UUID userId;
    private String email;
    private String firstName;
    private String lastName;
    private String companyName;
    @Enumerated(EnumType.STRING)
    private TenantRole tenantRole;
}
