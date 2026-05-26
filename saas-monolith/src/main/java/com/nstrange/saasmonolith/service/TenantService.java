package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.TenantCreateRequest;
import com.nstrange.saasmonolith.dto.TenantResponse;
import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.entity.TenantStatus;
import com.nstrange.saasmonolith.repository.TenantRepo;
import com.nstrange.saasmonolith.mapper.TenantMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TenantService {

    private final TenantRepo tenantRepo;
    private final TenantMapper tenantMapper;

    public TenantService(TenantRepo tenantRepo, TenantMapper tenantMapper) {
        this.tenantRepo = tenantRepo;
        this.tenantMapper = tenantMapper;
    }

    public TenantResponse createTenant(TenantCreateRequest tenantDto) {
        Tenant tenant = tenantMapper.toEntity(tenantDto);
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setOnboardingDate(Instant.now());

        Tenant savedTenant = tenantRepo.save(tenant);
        return tenantMapper.toResponse(savedTenant);
    }

}
