package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.AuthUserResponse;
import com.nstrange.saasmonolith.dto.JwtResponseDto;
import com.nstrange.saasmonolith.service.AuthUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth-users")
public class AuthUserController {

    private final AuthUserService authUserService;

    public AuthUserController(AuthUserService authUserService) {
        this.authUserService = authUserService;
    }

//    @PostMapping("/create-platform-admin")
//    public ResponseEntity<AuthUserResponse> createPlatformAdminAuthUser(@RequestHeader String email, @RequestHeader String secureKey) {
//        log.info("Received request to create platform admin user with email: {}", email);
//        if (!"narvar007".equals(secureKey)) {
//            log.error("Unauthorized attempt to create platform admin user with email: {}", email);
//            return ResponseEntity.status(403).build();
//        }
//        AuthUserResponse response = authUserService.createPlatformAdminAuthUser(email);
//        return ResponseEntity.status(201).body(response);
//    }

    @PostMapping("/otp-login/generate")
    public ResponseEntity<String> generateOtp(@RequestParam("email") String email) {
        log.info("Received request to generate login OTP for email: {}", email);
        String message = authUserService.generateAndSendOtpToEmail(email);
        return ResponseEntity.status(HttpStatus.OK).body(message);
    }

    @GetMapping("/otp-login/verify")
    public ResponseEntity<JwtResponseDto> verifyOtp(@RequestParam("email") String email, @RequestParam("otp") Integer otp) {
        log.info("Received request to verify OTP for email: {}", email);
        JwtResponseDto jwtResponse = authUserService.verifyOtpAndGenerateToken(email, otp);
        return ResponseEntity.status(HttpStatus.OK).body(jwtResponse);
    }

    @PostMapping("/change-password")
    public ResponseEntity<AuthUserResponse> changePassword(Authentication authentication, @RequestParam("new_password") String newPassword) {
        log.info("Received request to change password for user: {}", authentication.getName());
        String email = authentication.getName();
        AuthUserResponse response = authUserService.changePassword(email, newPassword);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}