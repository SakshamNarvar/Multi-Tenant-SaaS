package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.entity.Tenant;
import com.nstrange.saasmonolith.entity.TenantRole;
import com.nstrange.saasmonolith.entity.TenantMember;
import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantMemberService {

    private final TenantMemberRepo tenantMemberRepo;
    private final AuthUserRepo authUserRepo;
    private final PasswordEncoder passwordEncoder;

    public void createAdminForTenant(Tenant tenant, String adminEmail) {

        // 1. Check if AuthUser already exists (in case they have an account) or create a new one
        AuthUser authUser = authUserRepo.findByEmail(adminEmail).orElseGet(() -> {
            String plainPassword = generateRandomPassword();
            AuthUser newUser = new AuthUser();
            newUser.setEmail(adminEmail);
            newUser.setPassword(passwordEncoder.encode(plainPassword));
            newUser.setPlainPassword(plainPassword); // Only for demo purposes
            AuthUser savedAuthUser = authUserRepo.save(newUser);

            // Dummy logic to send email
            log.info("MOCK EMAIL: Welcome to SmartBilling! Your admin account for {} has been created.", tenant.getName());
            log.info("MOCK EMAIL: Email: {} | Temporary Password: {}", adminEmail, plainPassword);

            return savedAuthUser;
        });

        // 2. Create the mapping in TenantUser
        TenantMember admin = new TenantMember();
        admin.setTenant(tenant);
        admin.setEmail(adminEmail);
        admin.setAuthUserId(authUser.getId());
        admin.setRole(TenantRole.TENANT_ADMIN);
        admin.setIsActive(true);
        // Assuming "first name", "last name" can be filled later via invite flow

        TenantMember savedAdmin = tenantMemberRepo.save(admin);
        log.info("Auto-created admin user {} for new tenant {}", adminEmail, tenant.getId());
    }

    private String generateRandomPassword() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[12];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
