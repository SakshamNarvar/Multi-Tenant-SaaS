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
    private final TenantUserService tenantUserService;

    public TenantService(TenantRepo tenantRepo, TenantMapper tenantMapper, TenantUserService tenantUserService) {
        this.tenantRepo = tenantRepo;
        this.tenantMapper = tenantMapper;
        this.tenantUserService = tenantUserService;
    }

    public TenantResponse createTenant(TenantCreateRequest tenantDto) {
        Tenant tenant = tenantMapper.toEntity(tenantDto);
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setOnboardingDate(Instant.now());

        Tenant savedTenant = tenantRepo.save(tenant);
        
        // Auto-create admin user for the new tenant
        tenantUserService.createAdminForTenant(savedTenant, tenantDto.getContactEmail());
        
        return tenantMapper.toResponse(savedTenant);
    }

}
