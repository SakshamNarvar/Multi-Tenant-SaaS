package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.TenantMemberRequest;
import com.nstrange.saasmonolith.dto.TenantMemberResponse;
import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.entity.TenantRole;
import com.nstrange.saasmonolith.entity.TenantMember;
import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import com.nstrange.saasmonolith.repository.TenantRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantMemberService {

    private final TenantMemberRepo tenantMemberRepo;
    private final AuthUserRepo authUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final TenantRepo tenantRepo;

    public void createAdminForTenant(Tenant tenant, String adminEmail) {

        // 1. Check if AuthUser already exists (in case they have an account) or create a new one
        log.info("Checking if AuthUser already exists...");
        AuthUser authUser = authUserRepo.findByEmail(adminEmail).orElseGet(() -> {
            log.info("No existing AuthUser found for email {}. Creating new admin user.", adminEmail);
            String plainPassword = generateRandomPassword();
            AuthUser newUser = new AuthUser();
            newUser.setEmail(adminEmail);
            newUser.setPassword(passwordEncoder.encode(plainPassword));
            newUser.setPlainPassword(plainPassword); // Only for demo purposes
            AuthUser savedAuthUser = authUserRepo.save(newUser);

            log.info("Successfully created an AuthUser.");
            // Dummy logic to send email
            log.info("MOCK EMAIL: Welcome to SmartBilling! Your admin account for {} has been created.", tenant.getName());
            log.info("MOCK EMAIL: Email: {} | Temporary Password: {}", adminEmail, plainPassword);

            return savedAuthUser;
        });

        // 2. Create the mapping in TenantUser
        log.info("Auto-creating admin user for new tenant.");
        TenantMember admin = new TenantMember();
        admin.setAuthUser(authUser);
        admin.setTenant(tenant);
        admin.setEmail(adminEmail);
        admin.setName("admin");
        admin.setRole(TenantRole.TENANT_ADMIN);
        admin.setIsActive(true);

        TenantMember savedAdmin = tenantMemberRepo.save(admin);
        log.info("Auto-created admin user {} for new tenant {}", adminEmail, tenant.getId());
    }

    public TenantMemberResponse createTenantMember(TenantMemberRequest request) {
        TenantMember tenantMember = new TenantMember();
        try {
            AuthUser authUser = authUserRepo.findAuthUserById(request.getAuthUser());
            tenantMember.setAuthUser(authUser);
        } catch (Exception e) {
            throw new IllegalArgumentException("AuthUser not found with ID: " + request.getAuthUser());
        }
        tenantMember.setEmail(request.getEmail());
        tenantMember.setName(request.getName());
        tenantMember.setRole(request.getRole());
        tenantMember.setIsActive(true);

        if (request.getTenant() != null) {
            Tenant tenant = tenantRepo.findById(request.getTenant())
                    .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
            tenantMember.setTenant(tenant);
        }

        TenantMember savedTenantMember = tenantMemberRepo.save(tenantMember);
        return mapToResponse(savedTenantMember);
    }

    public List<TenantMemberResponse> getAllTenantMembers() {
        return tenantMemberRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TenantMemberResponse getTenantMember(UUID id) {
        return tenantMemberRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public TenantMemberResponse updateTenantMember(UUID id, TenantMemberRequest request) {
        TenantMember tenantMember = tenantMemberRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tenant member not found"));

        if (request.getAuthUser() != null) {
            try {
                AuthUser authUser = authUserRepo.findAuthUserById(request.getAuthUser());
                tenantMember.setAuthUser(authUser);
            } catch (Exception e) {
                throw new IllegalArgumentException("AuthUser not found with ID: " + request.getAuthUser());
            }
        }
        if (request.getEmail() != null) {
            tenantMember.setEmail(request.getEmail());
        }

        if (request.getName() != null) {
            tenantMember.setName(request.getName());
        }

        if (request.getRole() != null) {
            tenantMember.setRole(request.getRole());
        }

        if (request.getTenant() != null) {
            Tenant tenant = tenantRepo.findById(request.getTenant())
                    .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
            tenantMember.setTenant(tenant);
        }

        TenantMember savedTenantMember = tenantMemberRepo.save(tenantMember);
        return mapToResponse(savedTenantMember);
    }

    public void deleteTenantMember(UUID id) {
        tenantMemberRepo.deleteById(id);
    }

    private TenantMemberResponse mapToResponse(TenantMember tenantMember) {
        TenantMemberResponse response = new TenantMemberResponse();
        response.setId(tenantMember.getId());
        response.setAuthUser(tenantMember.getAuthUser().getId());
        response.setEmail(tenantMember.getEmail());
        response.setName(tenantMember.getName());
        response.setRole(tenantMember.getRole());
        response.setIsActive(tenantMember.getIsActive());
        if (tenantMember.getTenant() != null) {
            response.setTenant(tenantMember.getTenant().getId());
        }
        return response;
    }

    private String generateRandomPassword() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[12];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
