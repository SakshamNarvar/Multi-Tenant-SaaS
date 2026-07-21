package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.AuthUserResponse;
import com.nstrange.saasmonolith.dto.AuthUserRequest;
import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.entity.AuthUserRole;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class AuthUserService {

    private final AuthUserRepo authUserRepo;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    public AuthUserService(AuthUserRepo authUserRepo, PasswordEncoder passwordEncoder, RefreshTokenService refreshTokenService, JwtService jwtService) {
        this.authUserRepo = authUserRepo;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
    }

//    public AuthUserResponse createAuthUser(AuthUserRequest request) {
//        if (request.getEmail() == null || request.getEmail().isBlank()) {
//            throw new IllegalArgumentException("Email is required");
//        }
//        if (authUserRepo.existsByEmail(request.getEmail())) {
//            throw new IllegalArgumentException("Auth user with this email already exists.");
//        }
//        if (request.getPassword() == null || request.getPassword().isBlank()) {
//            throw new IllegalArgumentException("Password is required");
//        }
//        log.info("Creating new AuthUser with email: {}", request.getEmail());
//        AuthUser authUser = new AuthUser();
//        authUser.setEmail(request.getEmail());
//        authUser.setPlainPassword(request.getPassword());
//        authUser.setPassword(passwordEncoder.encode(request.getPassword()));
//
//        AuthUser savedAuthUser = authUserRepo.save(authUser);
//        log.info("Successfully created an AuthUser with email: {}", savedAuthUser.getEmail());
//        return mapToResponse(savedAuthUser);
//    }

    public AuthUserResponse generateAdminAuthUserForTenant(String adminEmail) {
        log.info("Checking if AuthUser already exists...");
        if (adminEmail == null || adminEmail.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        } else if (authUserRepo.existsByEmail(adminEmail)) {
            throw new IllegalArgumentException("Auth user with this email already exists.");
        } else {
            log.info("No existing AuthUser found for email {}. Creating new admin user.", adminEmail);
            String plainPassword = generateRandomPassword();
            AuthUser newUser = new AuthUser();
            newUser.setEmail(adminEmail);
            newUser.setPlainPassword(plainPassword);
            newUser.setPassword(passwordEncoder.encode(plainPassword));
            newUser.setRole(AuthUserRole.TENANT_ADMIN);
            AuthUser savedNewUser = authUserRepo.save(newUser);
            log.info("Successfully created an AuthUser with email: {}", savedNewUser.getEmail());

            log.info("Creating a refresh token for the new admin user...");
            refreshTokenService.generateRefreshToken(savedNewUser.getEmail());
            log.info("Successfully created a refresh token for AuthUser with email: {}", savedNewUser.getEmail());

            log.info("Generating an access token for the new admin user...");
            String accessToken = jwtService.generateAccessToken(savedNewUser.getEmail());
            log.info("Successfully generated an access token for AuthUser with email: {}, Access Token: {}", savedNewUser.getEmail(), accessToken);

            log.info("MOCK EMAIL: Welcome to SmartBilling! Your admin account for {} has been created.", adminEmail);
            log.info("MOCK EMAIL: Email: {} | Temporary Password: {}", adminEmail, plainPassword);
            log.info("MOCK EMAIL: Please login and change your password immediately.");

            return mapToResponse(savedNewUser);
        }
    }

    public AuthUser generateAuthUserForTenantMember(String memberEmail, AuthUserRole role) {
        log.info("Checking if AuthUser already exists...");
        if (memberEmail == null || memberEmail.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        } else if (authUserRepo.existsByEmail(memberEmail)) {
            throw new IllegalArgumentException("Auth user with this email already exists.");
        } else if (role == null) {
            throw new IllegalArgumentException("Role is required");
        } else {
            log.info("No existing AuthUser found for email {}. Creating new tenant member user.", memberEmail);
            String plainPassword = generateRandomPassword();
            AuthUser newUser = new AuthUser();
            newUser.setEmail(memberEmail);
            newUser.setPlainPassword(plainPassword);
            newUser.setPassword(passwordEncoder.encode(plainPassword));
            newUser.setRole(role);
            AuthUser savedNewUser = authUserRepo.save(newUser);
            log.info("Successfully created an AuthUser. Email: {} | Temporary Password: {}", memberEmail, plainPassword);
            return savedNewUser;
        }
    }

//    public List<AuthUserResponse> getAllAuthUsers() {
//        log.info("Retrieving all AuthUsers from the database...");
//        return authUserRepo.findAll().stream()
//                .map(this::mapToResponse)
//                .toList();
//    }
//
//    public AuthUserResponse getAuthUser(UUID id) {
//        log.info("Retrieving AuthUser with ID: {}", id);
//        return authUserRepo.findById(id)
//                .map(this::mapToResponse)
//                .orElse(null);
//    }

//    public AuthUserResponse updateAuthUser(UUID id, AuthUserRequest request) {
//        AuthUser authUser = authUserRepo.findById(id)
//                .orElseThrow(() -> new IllegalArgumentException("Auth user not found"));
//        log.info("Updating AuthUser with ID: {}", id);
//        if (request.getEmail() != null) {
//            if (!request.getEmail().equals(authUser.getEmail()) && authUserRepo.existsByEmail(request.getEmail())) {
//                throw new IllegalArgumentException("Auth user with this email already exists.");
//            }
//            authUser.setEmail(request.getEmail());
//        }
//
//        if (request.getPassword() != null) {
//            authUser.setPlainPassword(request.getPassword());
//            authUser.setPassword(passwordEncoder.encode(request.getPassword()));
//        }
//
//        log.info("Saving updated AuthUser with ID: {}", id);
//        AuthUser savedAuthUser = authUserRepo.save(authUser);
//        return mapToResponse(savedAuthUser);
//    }

//    public void deleteAuthUser(UUID id) {
//        log.info("Deleting AuthUser with ID: {}", id);
//        authUserRepo.deleteById(id);
//    }

    private AuthUserResponse mapToResponse(AuthUser authUser) {
        AuthUserResponse response = new AuthUserResponse();
        response.setId(authUser.getId());
        response.setEmail(authUser.getEmail());
        response.setPassword(authUser.getPassword());
        response.setPlainPassword(authUser.getPlainPassword());
        response.setRole(authUser.getRole());
        return response;
    }

    private String generateRandomPassword() {
        log.info("Generating a secure random password...");
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[12];
        random.nextBytes(bytes);
        log.info("Generated 12-byte random password with {}", random.getAlgorithm());
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // only for one-time creation, comment out after first run
    public AuthUserResponse createPlatformAdminAuthUser() {
        String adminEmail = "platform-admin@example.com";
        String plainPassword = generateRandomPassword();
        AuthUser authUser = new AuthUser();
        authUser.setEmail(adminEmail);
        authUser.setPlainPassword(plainPassword);
        authUser.setPassword(passwordEncoder.encode(plainPassword));
        authUser.setRole(AuthUserRole.SYSTEM_ADMIN);
        AuthUser savedAuthUser = authUserRepo.save(authUser);

        log.info("Successfully created an AuthUser with email: {}", adminEmail);

        refreshTokenService.generateRefreshToken(adminEmail);
        log.info("Successfully created a refresh token for AuthUser with email: {}", adminEmail);

        log.info("Generating an access token for the new admin user...");
        String accessToken = jwtService.generateAccessToken(adminEmail);
        log.info("Successfully generated an access token for AuthUser with email: {}, Access Token: {}", adminEmail, accessToken);

        return mapToResponse(savedAuthUser);
    }
}

