package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.entity.CustomerType;
import com.nstrange.saasmonolith.entity.ErrorCode;
import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.entity.TenantStatus;
import com.nstrange.saasmonolith.exception.ChargePilotException;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import com.nstrange.saasmonolith.repository.TenantRepo;
import com.nstrange.saasmonolith.mapper.TenantMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class TenantService {

    private final TenantRepo tenantRepo;
    private final TenantMapper tenantMapper;
    private final TenantMemberService tenantMemberService;
    private final CustomerService customerService;
    private final TenantMemberRepo tenantMemberRepo;

    public TenantService(
            TenantRepo tenantRepo,
            TenantMapper tenantMapper,
            TenantMemberService tenantMemberService,
            CustomerService customerService,
            TenantMemberRepo tenantMemberRepo) {
        this.tenantRepo = tenantRepo;
        this.tenantMapper = tenantMapper;
        this.tenantMemberService = tenantMemberService;
        this.customerService = customerService;
        this.tenantMemberRepo = tenantMemberRepo;
    }

    @Transactional
    public TenantResponse createTenant(TenantCreateRequest tenantDto) {
        log.info("Checking duplicate tenants...");
        if (tenantRepo.existsByName(tenantDto.getName())) {
            log.error("Tenant with this name already exists.");
            throw new ChargePilotException(ErrorCode.TENANT_NAME_ALREADY_EXISTS);
        }
        if (tenantRepo.existsByContactEmail(tenantDto.getContactEmail())) {
            log.error("Tenant with this contact email already exists.");
            throw new ChargePilotException(ErrorCode.TENANT_EMAIL_ALREADY_EXISTS);
        }
        if (tenantRepo.existsByContactNumber(tenantDto.getContactNumber())) {
            log.error("Tenant with this contact number already exists.");
            throw new ChargePilotException(ErrorCode.TENANT_NUMBER_ALREADY_EXISTS);
        }
        if (tenantRepo.existsByBillingAddress(tenantDto.getBillingAddress())) {
            log.error("Tenant with this billing address already exists.");
            throw new ChargePilotException(ErrorCode.TENANT_ADDRESS_ALREADY_EXISTS);
        }
        if (tenantRepo.existsByWebsite(tenantDto.getWebsite())) {
            log.error("Tenant with this website already exists.");
            throw new ChargePilotException(ErrorCode.TENANT_WEBSITE_ALREADY_EXISTS);
        }
        if (tenantRepo.existsByEmailDomain(tenantDto.getEmailDomain())) {
            log.error("Email domain already exists. Choose a different one.");
            throw new ChargePilotException(ErrorCode.TENANT_DOMAIN_ALREADY_EXISTS);
        }
        log.info("No duplicate tenants found.");

        Tenant tenant = tenantMapper.toEntity(tenantDto);
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setOnboardingDate(Instant.now());

        log.info("Creating tenant with name: {}, contact email: {}, country: {}, timezone: {}, currency: {}, billing address: {}, contact number: {}, website: {}, email domain: {}, status: {}, onboarding date: {}"
                ,tenant.getName(), tenant.getContactEmail(), tenant.getCountry(), tenant.getTimezone(),
                tenant.getCurrency(), tenant.getBillingAddress(), tenant.getContactNumber(),
                tenant.getWebsite(), tenant.getEmailDomain(), tenant.getStatus(), tenant.getOnboardingDate());

        Tenant savedTenant = tenantRepo.save(tenant);
        log.info("Tenant created with name: {}, ID: {}", savedTenant.getName(), savedTenant.getId());

        // Auto-create Customer for the new tenant
        log.info("Creating platform-level Customer profile for tenant name: {}, ID: {}", savedTenant.getName(), savedTenant.getId());
        CustomerRequest customer = new CustomerRequest();

        customer.setName(savedTenant.getName());
        customer.setEmail(savedTenant.getContactEmail());
        customer.setTenant(savedTenant.getId());
        customer.setType(CustomerType.PLATFORM_USER);
        log.info("Customer creation request - Name: {}, Email: {}, Tenant ID: {}, Customer Type: {}",
                customer.getName(), customer.getEmail(), customer.getTenant(), customer.getType());
        customerService.createCustomer(customer);

        // Auto-create admin user for the new tenant
        log.info("Creating admin account for tenant name: {}, on email: {}", savedTenant.getName(), savedTenant.getContactEmail());
        tenantMemberService.createAdminForTenant(savedTenant, savedTenant.getContactEmail());
        
        return tenantMapper.toResponse(savedTenant);
    }

    public TenantResponse getTenantDetailsSys(UUID tenantId) {
        return tenantRepo.findById(tenantId)
                .map(tenantMapper::toResponse)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.TENANT_NOT_FOUND_BY_ID));
    }

    public TenantResponse getTenantDetails(String tenantMemberEmail) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        return tenantRepo.findById(tenantId)
                .map(tenantMapper::toResponse)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.TENANT_NOT_FOUND_BY_ID));
    }

    public TenantResponse updateTenant(String tenantAdminEmail, TenantUpdateRequest tenantDto) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantAdminEmail);
        Tenant tenant = validateDtoForUpdate(tenantDto, validateTenantExists(tenantId));

        Tenant updatedTenant = tenantRepo.save(tenant);
        log.info("Tenant updated and saved with ID={}", updatedTenant.getId());

        return tenantMapper.toResponse(updatedTenant);
    }

//    public TenantResponse updateTenant(String tenantAdminEmail, TenantUpdateRequest tenantDto) {
//        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantAdminEmail);
//        Tenant tenant = validateTenantExists(tenantId);
//
//        log.info("Starting update for tenantId={} with payload={}", tenantId, tenantDto);
//        if (tenantDto.getName() != null && !tenantDto.getName().isEmpty()) {
//            tenant.setName(tenantDto.getName());
//        }
//        if (tenantDto.getContactEmail() != null && !tenantDto.getContactEmail().isEmpty() && tenantDto.getContactEmail().contains("@")) {
//            tenant.setContactEmail(tenantDto.getContactEmail());
//        }
//        if (tenantDto.getCountry() != null && tenantDto.getCountry().length() == 3 && tenantDto.getCountry().matches("[A-Z]{3}")) {
//            tenant.setCountry(tenantDto.getCountry());
//        }
//        if (tenantDto.getTimezone() != null && tenantDto.getTimezone().length() == 5 && tenantDto.getTimezone().startsWith("+") && tenantDto.getTimezone().matches("\\+\\d{2}\\d{2}")) {
//            tenant.setTimezone(tenantDto.getTimezone());
//        }
//        if (tenantDto.getCurrency() != null && tenantDto.getCurrency().length() == 3 && tenantDto.getCurrency().matches("[A-Z]{3}")) {
//            tenant.setCurrency(tenantDto.getCurrency());
//        }
//        if (tenantDto.getBillingAddress() != null && !tenantDto.getBillingAddress().isEmpty()) {
//            tenant.setBillingAddress(tenantDto.getBillingAddress());
//        }
//        if (tenantDto.getContactNumber() != null && tenantDto.getContactNumber().length() == 10 && tenantDto.getContactNumber().matches("\\d+")) {
//            tenant.setContactNumber(tenantDto.getContactNumber());
//        }
//        if (tenantDto.getWebsite() != null && !tenantDto.getWebsite().isEmpty() && tenantDto.getWebsite().startsWith("www.")) {
//            tenant.setWebsite(tenantDto.getWebsite());
//        }
//        if (tenantDto.getEmailDomain() != null && !tenantDto.getEmailDomain().isEmpty() && tenantDto.getEmailDomain().startsWith("@")) {
//            tenant.setEmailDomain(tenantDto.getEmailDomain());
//        }
//        if (tenantDto.getLogoUrl() != null && !tenantDto.getLogoUrl().isEmpty() && tenantDto.getLogoUrl().startsWith("www.")) {
//            tenant.setLogoUrl(tenantDto.getLogoUrl());
//        }
//
//        Tenant updatedTenant = tenantRepo.save(tenant);
//        log.info("Tenant updated and saved with ID={}", updatedTenant.getId());
//
//        return tenantMapper.toResponse(updatedTenant);
//    }

    public TenantResponse updateTenantEmail(UUID tenantId, String newEmail) {
        Tenant tenant = validateTenantExists(tenantId);
        // add otp verification logic here
        return tenantMapper.toResponse(tenant);
    }

    public List<TenantResponse> getAllTenants() {
        log.info("Fetching all tenants from the repository");

        return tenantRepo.findAll().stream()
                .map(tenantMapper::toResponse)
                .toList();
    }

    public String updateTenantStatus(UUID tenantId, TenantStatus status) {

        Tenant tenant = validateTenantExists(tenantId);
        log.info("Updating status for tenant with ID: {} to {}", tenantId, status);
        tenant.setStatus(status);
        tenantRepo.save(tenant);

        return "Tenant status updated successfully to " + status;
    }

    public void deleteTenant(UUID tenantId) {
        log.info("Checking valid tenant exists or not with tenant id: {}", tenantId);
        if (!tenantRepo.existsById(tenantId)) {
            log.warn("Attempted to delete tenant with ID: {} but it does not exist.", tenantId);
            throw new ChargePilotException(ErrorCode.TENANT_NOT_FOUND_BY_ID);
        }

        tenantMemberService.deleteAllTenantMembersForTenant(tenantId);

        log.info("Deleting tenant with ID: {}", tenantId);
        tenantRepo.deleteById(tenantId);
    }

    private Tenant validateTenantExists(UUID tenantId) {
        log.info("Finding valid tenant with tenant id: {}", tenantId);

        return tenantRepo.findById(tenantId).orElseThrow(
                () -> new ChargePilotException(ErrorCode.TENANT_NOT_FOUND_BY_ID)
        );
    }

    private Tenant validateDtoForUpdate(TenantUpdateRequest tenantDto, Tenant tenant) {
        if (tenantDto.getName() != null && !tenantDto.getName().isEmpty()) {
            tenant.setName(tenantDto.getName());
        }
//        if (tenantDto.getContactEmail() != null && !tenantDto.getContactEmail().isEmpty() && tenantDto.getContactEmail().contains("@")) {
//            tenant.setContactEmail(tenantDto.getContactEmail());
//        }
        if (tenantDto.getCountry() != null && tenantDto.getCountry().length() == 3 && tenantDto.getCountry().matches("[A-Z]{3}")) {
            tenant.setCountry(tenantDto.getCountry());
        }
        if (tenantDto.getTimezone() != null && tenantDto.getTimezone().length() == 5 && tenantDto.getTimezone().startsWith("+") && tenantDto.getTimezone().matches("\\+\\d{2}\\d{2}")) {
            tenant.setTimezone(tenantDto.getTimezone());
        }
        if (tenantDto.getCurrency() != null && tenantDto.getCurrency().length() == 3 && tenantDto.getCurrency().matches("[A-Z]{3}")) {
            tenant.setCurrency(tenantDto.getCurrency());
        }
        if (tenantDto.getBillingAddress() != null && !tenantDto.getBillingAddress().isEmpty()) {
            tenant.setBillingAddress(tenantDto.getBillingAddress());
        }
        if (tenantDto.getContactNumber() != null && tenantDto.getContactNumber().length() == 10 && tenantDto.getContactNumber().matches("\\d+")) {
            tenant.setContactNumber(tenantDto.getContactNumber());
        }
        if (tenantDto.getWebsite() != null && !tenantDto.getWebsite().isEmpty() && tenantDto.getWebsite().startsWith("www.")) {
            tenant.setWebsite(tenantDto.getWebsite());
        }
        if (tenantDto.getEmailDomain() != null && !tenantDto.getEmailDomain().isEmpty() && tenantDto.getEmailDomain().startsWith("@")) {
            tenant.setEmailDomain(tenantDto.getEmailDomain());
        }
        if (tenantDto.getLogoUrl() != null && !tenantDto.getLogoUrl().isEmpty() && tenantDto.getLogoUrl().startsWith("www.")) {
            tenant.setLogoUrl(tenantDto.getLogoUrl());
        }
        return tenant;
    }
}