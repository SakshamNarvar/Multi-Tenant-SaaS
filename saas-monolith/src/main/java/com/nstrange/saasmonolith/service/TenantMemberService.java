package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import com.nstrange.saasmonolith.repository.TenantRepo;
//import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

//import java.security.SecureRandom;
//import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class TenantMemberService {

    private final TenantMemberRepo tenantMemberRepo;
    private final AuthUserRepo authUserRepo;
    private final TenantRepo tenantRepo;
    private final AuthUserService authUserService;

    public TenantMemberService(TenantMemberRepo tenantMemberRepo, AuthUserRepo authUserRepo, TenantRepo tenantRepo, AuthUserService authUserService) {
        this.tenantMemberRepo = tenantMemberRepo;
        this.authUserRepo = authUserRepo;
        this.tenantRepo = tenantRepo;
        this.authUserService = authUserService;
    }

    public void createAdminForTenant(Tenant tenant, String adminEmail) {

        AuthUserResponse authUser = authUserService.generateAdminAuthUserForTenant(adminEmail);

        log.info("Auto-creating admin user for new tenant.");
        TenantMember admin = new TenantMember();
        admin.setAuthUser(authUserRepo.findAuthUserById(authUser.getId()));
        admin.setTenant(tenant);
        admin.setEmail(adminEmail);
        admin.setName(tenant.getName() + " --ADMIN");
        admin.setRole(TenantMemberRole.ADMIN);
        admin.setIsActive(true);

        TenantMember savedAdmin = tenantMemberRepo.save(admin);
        log.info("Auto-created admin user {} for new tenant {}", savedAdmin.getEmail(), tenant.getId());
    }

    public TenantMemberResponse createTenantMember(UUID tenantId, UUID tenantAdminId, TenantMemberCreateRequest request) {
        log.info("Creating tenant member for tenant {} by admin {}", tenantId, tenantAdminId);
        if (!tenantRepo.existsById(tenantId)) {
            throw new IllegalArgumentException("Tenant not found");
        }
        if (!tenantMemberRepo.existsById(tenantAdminId)) {
            throw new IllegalArgumentException("Tenant admin not found");
        }

        AuthUserRole role;
        switch (request.getRole()) {
            case ADMIN -> role = AuthUserRole.TENANT_ADMIN;
            case DEVELOPER -> role = AuthUserRole.TENANT_DEVELOPER;
            case VIEWER -> role = AuthUserRole.TENANT_VIEWER;
            default -> throw new IllegalArgumentException("Invalid role: " + request.getRole());
        }
        log.info("Generating AuthUser for tenant member with email {} and role {}", request.getEmail(), role);
        AuthUser authUser = authUserService.generateAuthUserForTenantMember(request.getEmail(), role);

        TenantMember tenantMember = new TenantMember();
        tenantMember.setAuthUser(authUser);
        tenantMember.setTenant(tenantRepo.findTenantById(tenantId));
        tenantMember.setEmail(request.getEmail());
        tenantMember.setName(request.getName());
        tenantMember.setRole(request.getRole());
        tenantMember.setIsActive(true);

        TenantMember savedTenantMember = tenantMemberRepo.save(tenantMember);
        log.info("Successfully created tenant member {} for tenant {}", savedTenantMember.getName(), tenantId);
        return mapToResponse(savedTenantMember);

//        TenantMember tenantMember = new TenantMember();
//        try {
//            AuthUser authUser = authUserRepo.findAuthUserById(request.getAuthUser());
//            tenantMember.setAuthUser(authUser);
//        } catch (Exception e) {
//            throw new IllegalArgumentException("AuthUser not found with ID: " + request.getAuthUser());
//        }
//        tenantMember.setEmail(request.getEmail());
//        tenantMember.setName(request.getName());
//        tenantMember.setRole(request.getRole());
//        tenantMember.setIsActive(true);
//
//        if (request.getTenant() != null) {
//            Tenant tenant = tenantRepo.findById(request.getTenant())
//                    .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
//            tenantMember.setTenant(tenant);
//        }
//
//        TenantMember savedTenantMember = tenantMemberRepo.save(tenantMember);
//        return mapToResponse(savedTenantMember);
    }

    public List<TenantMemberResponse> getAllTenantMembers(UUID tenantId, UUID tenantAdminId) {
        if (!tenantRepo.existsById(tenantId)) {
            throw new IllegalArgumentException("Tenant not found");
        }
        if (!tenantMemberRepo.existsById(tenantAdminId)) {
            throw new IllegalArgumentException("Tenant admin not found");
        }

        TenantMember adminMember = tenantMemberRepo.findById(tenantAdminId)
                .orElseThrow(() -> new IllegalArgumentException("Tenant admin not found"));

        if (adminMember.getRole() != TenantMemberRole.ADMIN) {
            throw new IllegalArgumentException("User is not a tenant admin");
        }

        return tenantMemberRepo.findTenantMembersByTenant_Id(tenantId).stream()
                .map(this::mapToResponse)
                .toList();

//        return tenantMemberRepo.findAll().stream()
//                .map(this::mapToResponse)
//                .toList();
    }

    public List<TenantMemberResponse> getAll() {
        return tenantMemberRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TenantMemberResponse getTenantMember(UUID id) {
        return tenantMemberRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public TenantMemberResponse getTenantMemberByAdmin(UUID tenantId, UUID tenantAdminId, UUID id) {
        if (!tenantRepo.existsById(tenantId)) {
            throw new IllegalArgumentException("Tenant not found");
        }
        if (!tenantMemberRepo.existsById(tenantAdminId)) {
            throw new IllegalArgumentException("Tenant admin not found");
        }
        TenantMember adminMember = tenantMemberRepo.findTenantMemberById(tenantAdminId);
        if (adminMember.getRole() != TenantMemberRole.ADMIN) {
            throw new IllegalArgumentException("User is not a tenant admin");
        }
        return mapToResponse(tenantMemberRepo.findTenantMemberById(id));

//        return tenantMemberRepo.findById(id)
//                .map(this::mapToResponse)
//                .orElse(null);
    }

    public TenantMemberResponse getTenantMemberSelf(UUID tenantId, UUID tenantMemberId, UUID id) {
        if (!tenantRepo.existsById(tenantId)) {
            throw new IllegalArgumentException("Tenant not found");
        }
        if (!tenantMemberRepo.existsById(tenantMemberId)) {
            throw new IllegalArgumentException("Tenant member not found");
        }
        if (!tenantMemberId.equals(id)) {
            throw new IllegalArgumentException("Tenant member can only access their own details");
        }

        return tenantMemberRepo.findById(tenantMemberId)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public TenantMemberResponse updateTenantMember(UUID tenantId, UUID tenantAdminId, UUID id, TenantMemberUpdateRequest request) {
        if (!tenantRepo.existsById(tenantId)) {
            throw new IllegalArgumentException("Tenant not found");
        }
        if (!tenantMemberRepo.existsById(tenantAdminId)) {
            throw new IllegalArgumentException("Tenant admin not found");
        }
        TenantMember adminMember = tenantMemberRepo.findTenantMemberById(tenantAdminId);
        if (adminMember.getRole() != TenantMemberRole.ADMIN) {
            throw new IllegalArgumentException("User is not a tenant admin");
        }
        if (!tenantMemberRepo.existsById(id)) {
            throw new IllegalArgumentException("Tenant member not found");
        }

        TenantMember tenantMember = tenantMemberRepo.findTenantMemberById(id);

//        if (request.getAuthUser() != null) {
//            try {
//                AuthUser authUser = authUserRepo.findAuthUserById(request.getAuthUser());
//                tenantMember.setAuthUser(authUser);
//            } catch (Exception e) {
//                throw new IllegalArgumentException("AuthUser not found with ID: " + request.getAuthUser());
//            }
//        }
        if (request.getEmail() != null) {
            tenantMember.setEmail(request.getEmail());
        }

        if (request.getName() != null) {
            tenantMember.setName(request.getName());
        }

        if (request.getRole() != null) {
            tenantMember.setRole(request.getRole());
        }
//
//        if (request.getTenant() != null) {
//            Tenant tenant = tenantRepo.findById(request.getTenant())
//                    .orElseThrow(() -> new IllegalArgumentException("Tenant not found"));
//            tenantMember.setTenant(tenant);
//        }

        return mapToResponse(tenantMemberRepo.save(tenantMember));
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
        response.setTenant(tenantMember.getTenant().getId());
        return response;
    }

//    private String generateRandomPassword() {
//        SecureRandom random = new SecureRandom();
//        byte[] bytes = new byte[12];
//        random.nextBytes(bytes);
//        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
//    }
}
