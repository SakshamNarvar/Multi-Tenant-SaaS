package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.TenantCreateRequest;
import com.nstrange.saasmonolith.dto.TenantResponse;
import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.entity.TenantStatus;
import com.nstrange.saasmonolith.dto.TenantUpdateRequest;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.TenantRepo;
import com.nstrange.saasmonolith.mapper.TenantMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class TenantService {

    private final TenantRepo tenantRepo;
    private final TenantMapper tenantMapper;
    private final TenantMemberService tenantMemberService;
    private final CustomerRepo customerRepo;

    public TenantService(TenantRepo tenantRepo, TenantMapper tenantMapper, TenantMemberService tenantMemberService, CustomerRepo customerRepo) {
        this.customerRepo = customerRepo;
        this.tenantRepo = tenantRepo;
        this.tenantMapper = tenantMapper;
        this.tenantMemberService = tenantMemberService;
    }

    public TenantResponse createTenant(TenantCreateRequest tenantDto) {
        if (tenantRepo.existsByContactEmail(tenantDto.getContactEmail())) {
            throw new IllegalArgumentException("Tenant with this contact email already exists.");
        }
        if (tenantRepo.existsByContactNumber(tenantDto.getContactNumber())) {
            throw new IllegalArgumentException("Tenant with this contact number already exists.");
        }
        if (tenantRepo.existsByWebsite(tenantDto.getWebsite())) {
            throw new IllegalArgumentException("Tenant with this website already exists.");
        }
        if (tenantRepo.existsByEmailDomain(tenantDto.getEmailDomain())) {
            throw new IllegalArgumentException("Email domain already exists. Choose a different one.");
        }

        Tenant tenant = tenantMapper.toEntity(tenantDto);
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setOnboardingDate(Instant.now());

        Tenant savedTenant = tenantRepo.save(tenant);
        
        // Auto-create admin user for the new tenant
        tenantMemberService.createAdminForTenant(savedTenant, tenantDto.getContactEmail());
        
        return tenantMapper.toResponse(savedTenant);
    }

    public TenantResponse getTenantDetails(UUID tenantId) {
        return tenantRepo.findById(tenantId)
                .map(tenantMapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
    }

    public TenantResponse updateTenant(UUID tenantId, TenantUpdateRequest tenantDto) {
        Tenant tenant = tenantRepo.findById(tenantId).orElseThrow(
                () -> new RuntimeException("Tenant not found")
        );
        if (tenantDto.getName() != null) {
            tenant.setName(tenantDto.getName());
        }
        if (tenantDto.getContactEmail() != null) {
            tenant.setContactEmail(tenantDto.getContactEmail());
        }
        if (tenantDto.getCountry() != null) {
            tenant.setCountry(tenantDto.getCountry());
        }
        if (tenantDto.getTimezone() != null) {
            tenant.setTimezone(tenantDto.getTimezone());
        }
        if (tenantDto.getDefaultCurrency() != null) {
            tenant.setDefaultCurrency(tenantDto.getDefaultCurrency());
        }
        if (tenantDto.getBillingAddress() != null) {
            tenant.setBillingAddress(tenantDto.getBillingAddress());
        }
        if (tenantDto.getContactNumber() != null) {
            tenant.setContactNumber(tenantDto.getContactNumber());
        }
        if (tenantDto.getWebsite() != null) {
            tenant.setWebsite(tenantDto.getWebsite());
        }
        if (tenantDto.getEmailDomain() != null) {
            tenant.setEmailDomain(tenantDto.getEmailDomain());
        }
        if (tenantDto.getLogoUrl() != null) {
            tenant.setLogoUrl(tenantDto.getLogoUrl());
        }
        if (tenantDto.getStatus() != null) {
            tenant.setStatus(tenantDto.getStatus());
        }
        if (tenantDto.getOnboardingDate() != null) {
            tenant.setOnboardingDate(tenantDto.getOnboardingDate());
        }
        if (tenantDto.getPlatformCustomerId() != null) {
            tenant.setPlatformCustomerId(customerRepo.getReferenceById(tenantDto.getPlatformCustomerId()));;
        }

        Tenant updatedTenant = tenantRepo.save(tenant);
        return tenantMapper.toResponse(updatedTenant);
    }
}
