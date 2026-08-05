package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.AuthUserResponse;
import com.nstrange.saasmonolith.dto.AuthUserRequest;
import com.nstrange.saasmonolith.dto.JwtResponseDto;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.exception.ChargePilotException;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import com.nstrange.saasmonolith.repository.VerificationOtpRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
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
    private final SmtpMailSenderService smtpMailSenderService;
    private final VerificationOtpRepo verificationOtpRepo;
    private final ApplicationEventPublisher eventPublisher;

    public AuthUserService(
            AuthUserRepo authUserRepo,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            JwtService jwtService,
            SmtpMailSenderService smtpMailSenderService,
            VerificationOtpRepo verificationOtpRepo,
            ApplicationEventPublisher eventPublisher
    ) {
        this.authUserRepo = authUserRepo;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.smtpMailSenderService = smtpMailSenderService;
        this.verificationOtpRepo = verificationOtpRepo;
        this.eventPublisher = eventPublisher;
    }

    public AuthUserResponse createAuthUser(AuthUserRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ChargePilotException(ErrorCode.AUTH_USER_EMAIL_REQUIRED);
        }
        if (authUserRepo.existsByEmail(request.getEmail())) {
            throw new ChargePilotException(ErrorCode.AUTH_USER_EMAIL_ALREADY_EXISTS);
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ChargePilotException(ErrorCode.AUTH_USER_PASSWORD_REQUIRED);
        }
        log.info("Creating new AuthUser with email: {}", request.getEmail());
        AuthUser authUser = new AuthUser();
        authUser.setEmail(request.getEmail());
        authUser.setPlainPassword(request.getPassword());
        authUser.setPassword(passwordEncoder.encode(request.getPassword()));

        AuthUser savedAuthUser = authUserRepo.save(authUser);
        log.info("Successfully created an AuthUser with email: {}", savedAuthUser.getEmail());
        return mapToResponse(savedAuthUser);
    }

    @Transactional
    public AuthUser generateAdminAuthUserForTenant(String adminEmail, String tenantName) {
        AuthUser savedNewUser = validateAndCreateAuthUser(adminEmail, AuthUserRole.TENANT_ADMIN);
        eventPublisher.publishEvent(new MailUserDetailsEvent(savedNewUser, tenantName));
//        mailAdminAuthUserDetails(savedNewUser, tenantName);
        return savedNewUser;
    }

    public AuthUser generateAuthUserForTenantMember(String memberEmail, AuthUserRole role) {
//        if (role == null) {
//            throw new IllegalArgumentException("Role is required");
//        }
        AuthUser savedNewUser = validateAndCreateAuthUser(memberEmail, role);
        mailAuthUserDetails(savedNewUser);
        return savedNewUser;
    }

    public List<AuthUserResponse> getAllAuthUsers() {
        log.info("Retrieving all AuthUsers from the database...");
        return authUserRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AuthUserResponse getAuthUser(UUID id) {
        log.info("Retrieving AuthUser with ID: {}", id);
        return authUserRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public AuthUserResponse updateAuthUser(UUID id, AuthUserRequest request) {
        AuthUser authUser = authUserRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.AUTH_USER_NOT_FOUND_BY_ID));
        log.info("Updating AuthUser with ID: {}", id);
        if (request.getEmail() != null) {
            if (!request.getEmail().equals(authUser.getEmail()) && authUserRepo.existsByEmail(request.getEmail())) {
                throw new ChargePilotException(ErrorCode.AUTH_USER_EMAIL_ALREADY_EXISTS);
            }
            authUser.setEmail(request.getEmail());
        }
        if (request.getPassword() != null) {
            authUser.setPlainPassword(request.getPassword());
            authUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        log.info("Saving updated AuthUser with ID: {}", id);
        AuthUser savedAuthUser = authUserRepo.save(authUser);
        return mapToResponse(savedAuthUser);
    }

    public void deleteAuthUser(UUID id) {
        if (!authUserRepo.existsById(id)) {
            log.warn("Attempted to delete AuthUser with ID: {} but it does not exist.", id);
            throw new ChargePilotException(ErrorCode.AUTH_USER_NOT_FOUND_BY_ID);
        }
        log.info("Deleting AuthUser with ID: {}", id);
        authUserRepo.deleteById(id);
        authUserRepo.flush(); // Ensure the deletion is executed immediately
        log.info("Successfully deleted AuthUser with ID: {}", id);
    }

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

    public AuthUserResponse changePassword(String email, String newPassword) {
        AuthUser authUser = authUserRepo.findByEmail(email)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.AUTH_USER_NOT_FOUND_BY_ID));
        authUser.setPlainPassword(newPassword);
        authUser.setPassword(passwordEncoder.encode(newPassword));
        AuthUser savedAuthUser = authUserRepo.save(authUser);
        log.info("Successfully changed password for AuthUser with email: {}", email);
        return mapToResponse(savedAuthUser);
    }

    public AuthUserResponse createPlatformAdminAuthUser(String email, String secureKey) {
        if (!"narvar007".equals(secureKey)) {
            log.error("Unauthorized attempt to create platform admin user with email: {}", email);
            throw new ChargePilotException(ErrorCode.SYSADMIN_SECURE_KEY_MISMATCH);
        }
        AuthUser savedAuthUser = validateAndCreateAuthUser(email, AuthUserRole.SYSTEM_ADMIN);

        return mapToResponse(savedAuthUser);
    }

//    public AuthUserResponse createPlatformAdminAuthUser(String email) {
//
//        AuthUser savedAuthUser = validateAndCreateAuthUser(email, AuthUserRole.SYSTEM_ADMIN);
//
//        return mapToResponse(savedAuthUser);
//    }

    private VerificationOtp getOrCreateVerificationOtp(String email) {
        if (!verificationOtpRepo.existsByEmail(email)) {
            VerificationOtp verificationOtp = new VerificationOtp();
            verificationOtp.setEmail(email);
            return verificationOtp;
        }
        return verificationOtpRepo.findVerificationOtpByEmail(email);
    }

    private Integer generateOtp() {
        return new SecureRandom().nextInt(900000) + 100000; // Generate a 6-digit OTP
    }

    public VerificationOtp generateOtpAndSave(String email) {
        VerificationOtp verificationOtp = getOrCreateVerificationOtp(email);

        Integer otp = generateOtp();
        verificationOtp.setOtp(otp);
        verificationOtp.setExpiresAt(Instant.now().plusSeconds(300)); // Set expiration = 300 seconds (5 minutes)
        verificationOtp.setAttempts(0);
        verificationOtp.setCreatedAt(Instant.now());

        verificationOtpRepo.save(verificationOtp);
        return verificationOtp;
    }

    public String generateAndSendOtpToEmail(String email) {
        VerificationOtp otp = generateOtpAndSave(email);
        smtpMailSenderService.sendEmail(
                email,
                "Your OTP for ChargePilot Login",
                String.format("Your OTP for login is: %d. It will expire in 5 minutes.", otp.getOtp())
        );
        log.info("Successfully sent OTP to email: {}", email);
        log.info("MOCK EMAIL: Your OTP for login is: {}. It will expire in {} minutes.", otp.getOtp(), Duration.between(Instant.now(), otp.getExpiresAt()).getSeconds() / 60);
        return "OTP successfully sent to email: " + email;
    }

    public JwtResponseDto verifyOtpAndGenerateToken(String email, Integer otp) {
        VerificationOtp verificationOtp = verificationOtpRepo.findByEmail(email)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.OTP_NOT_FOUND_BY_EMAIL));

        if (verificationOtp.getExpiresAt().isBefore(Instant.now())) {
            log.error("OTP for email {} has expired.", email);
            throw new ChargePilotException(ErrorCode.OTP_EXPIRED);
        }
        if (verificationOtp.getAttempts() >= 3) {
            log.error("Maximum OTP verification attempts exceeded for email {}.", email);
            throw new ChargePilotException(ErrorCode.OTP_ATTEMPTS_EXCEEDED);
        }
        if (!verificationOtp.getOtp().equals(otp)) {
            verificationOtp.setAttempts(verificationOtp.getAttempts() + 1);
            verificationOtpRepo.save(verificationOtp);
            log.error("Invalid OTP provided for email {}. Attempt remaining: {}.", email, 3 - verificationOtp.getAttempts());
            throw new ChargePilotException(ErrorCode.OTP_INVALID);
        }
        log.info("OTP verified successfully for email: {}", email);
        RefreshToken refreshToken = refreshTokenService.generateRefreshToken(email);
        String jwtToken = jwtService.generateAccessToken(email);
        JwtResponseDto responseDto = new JwtResponseDto();
        responseDto.setAccessToken(jwtToken);
        responseDto.setRefreshToken(refreshToken.getToken());
        responseDto.setUserEmail(email);

        log.info("Successfully generated JWT response for email: {}", email);
        return responseDto;
    }

    private AuthUser validateAndCreateAuthUser(String email, AuthUserRole role) {
//        log.info("Checking if AuthUser already exists...");
        if (email == null || email.isBlank()) {
            log.error("Email is required for creating AuthUser.");
            throw new ChargePilotException(ErrorCode.AUTH_USER_EMAIL_REQUIRED);
        }
        if (authUserRepo.existsByEmail(email)) {
            log.error("Auth user with email {} already exists.", email);
            throw new ChargePilotException(ErrorCode.AUTH_USER_EMAIL_ALREADY_EXISTS);
        }
//        log.info("No existing AuthUser found for email {}. Creating new user.", email);
        String plainPassword = generateRandomPassword();
        AuthUser newUser = new AuthUser();
        newUser.setEmail(email);
        newUser.setPlainPassword(plainPassword);
        newUser.setPassword(passwordEncoder.encode(plainPassword));
        newUser.setRole(role);
        AuthUser savedNewUser = authUserRepo.save(newUser);
        log.info("Successfully created an AuthUser with email: {} and role: {}", savedNewUser.getEmail(), savedNewUser.getRole());
        return savedNewUser;
    }

    private void mailAdminAuthUserDetails(AuthUser authUser, String tenantName) {
        smtpMailSenderService.sendEmail(
                authUser.getEmail(),
                "Welcome to ChargePilot! – Your Account Is Ready",
                String.format(
                        "Welcome to ChargePilot - A modern, smart billing platform!\nYour organization %s has been successfully created, and you’ve been assigned the Owner role.\n\n" +
                        "You can now sign in using the credentials below:\n\n" +
                        "Email: %s\nTemporary Password: %s\n\n" +
                        "For your security, this is a temporary password. You’ll be prompted to change it the first time you sign in. Please choose a strong, unique password and do not share it with anyone.\n\n" +
                        "If you did not expect this account to be created, please contact our support team immediately at saksham63tt@gmail.com", tenantName, authUser.getEmail(), authUser.getPlainPassword())
                );
        log.info("MOCK EMAIL: Welcome to ChargePilot - A modern, smart billing platform! Your account for {} has been created for {}", authUser.getEmail(), tenantName);
        logDetails(authUser);
    }

    private void mailAuthUserDetails(AuthUser authUser) {
        smtpMailSenderService.sendEmail(
                authUser.getEmail(),
                "Welcome to ChargePilot!",
                String.format("Your account has been created.\n\nEmail: %s\nTemporary Password: %s\n\nPlease login and change your password immediately.", authUser.getEmail(), authUser.getPlainPassword())
        );
        log.info("MOCK EMAIL: Welcome to ChargePilot - A modern, smart billing platform! Your account for {} has been created.", authUser.getEmail());
        logDetails(authUser);
    }

    private void logDetails(AuthUser authUser) {
        log.info("MOCK EMAIL: Email: {} | Temporary Password: {}", authUser.getEmail(), authUser.getPlainPassword());
        log.info("MOCK EMAIL: Please login and change your password immediately.");
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserCreatedEvent(MailUserDetailsEvent event) {
        mailAdminAuthUserDetails(event.getUser(), event.getTenantName());
    }
}