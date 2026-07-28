package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.LoginRequestDto;
import com.nstrange.saasmonolith.dto.JwtResponseDto;
import com.nstrange.saasmonolith.entity.RefreshToken;
import com.nstrange.saasmonolith.repository.RefreshTokenRepo;
import com.nstrange.saasmonolith.service.AuthUserServiceImpl;
import com.nstrange.saasmonolith.service.JwtService;
import com.nstrange.saasmonolith.service.RefreshTokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Slf4j
@RequestMapping("/auth/v1")
public class TokenController {

    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final AuthUserServiceImpl authUserService;
    private final JwtService jwtService;
    private final RefreshTokenRepo refreshTokenRepo;

    public TokenController(
            AuthenticationManager authenticationManager,
            RefreshTokenService refreshTokenService,
            AuthUserServiceImpl authUserService,
            JwtService jwtService,
            RefreshTokenRepo refreshTokenRepo
    ) {
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.authUserService = authUserService;
        this.jwtService = jwtService;
        this.refreshTokenRepo = refreshTokenRepo;
    }

//    @PostMapping("/login")
//    public ResponseEntity<JwtResponseDto> authenticateAndGetToken(@RequestBody LoginRequestDto loginRequestDto) {
//        log.info("Authenticating user with email: {}", loginRequestDto.getEmail());
//        try {
//            authenticationManager.authenticate(
//                    new UsernamePasswordAuthenticationToken(
//                            loginRequestDto.getEmail(),
//                            loginRequestDto.getPassword()
//                    )
//            );
//        } catch (AuthenticationException ex) {
//            log.error("Authentication failed for user: {}", loginRequestDto.getEmail());
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(null);
//        }
//        log.info("User authenticated successfully: {}", loginRequestDto.getEmail());
//        RefreshToken refreshToken = refreshTokenService.generateRefreshToken(loginRequestDto.getEmail());
//        log.info("Refresh token created for user: {}", loginRequestDto.getEmail());
//        String AuthUserEmail = authUserService.getUserByEmail(loginRequestDto.getEmail());
//        String jwtToken = jwtService.generateAccessToken(loginRequestDto.getEmail());
//        log.info("Access token generated for user: {}", loginRequestDto.getEmail());
//
//        JwtResponseDto jwtResponseDto = new JwtResponseDto();
//        jwtResponseDto.setAccessToken(jwtToken);
//        jwtResponseDto.setRefreshToken(refreshToken.getToken());
//        jwtResponseDto.setUserEmail(AuthUserEmail);
//        log.info("Returning JWT response for user: {}", loginRequestDto.getEmail());
//        return ResponseEntity.ok(jwtResponseDto);
//    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDto> authenticateAndGetToken(@RequestBody LoginRequestDto loginRequestDto) {
        String email = loginRequestDto.getEmail();

        log.info("Authenticating user with email: {}", email);
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            email,
                            loginRequestDto.getPassword()
                    )
            );
        } catch (AuthenticationException ex) {
            log.error("Authentication failed for user: {}", email);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(null);
        }
        log.info("User authenticated successfully: {}", email);

        RefreshToken refreshToken = refreshTokenService.generateRefreshToken(email);

        String jwtToken = jwtService.generateAccessToken(email);

        JwtResponseDto jwtResponseDto = new JwtResponseDto();
        jwtResponseDto.setAccessToken(jwtToken);
        jwtResponseDto.setRefreshToken(refreshToken.getToken());
        jwtResponseDto.setUserEmail(email);
        log.info("Returning JWT response for user: {}", email);

        return ResponseEntity.ok(jwtResponseDto);
    }

    // remove in next commit
    @GetMapping("/validate")
    public ResponseEntity<String> validateToken(@RequestHeader("Authorization") String authHeader) {
        log.info("Validating token from Authorization header");
        log.info("Authorization header = [{}]", authHeader);
        String token = authHeader.substring(7); // Remove "Bearer " prefix
        log.info("Extracted token: {}", token);
        String email = jwtService.extractEmail(token);
        log.info("Extracted email from token: {}", email);
        UserDetails userDetails = authUserService.loadUserByUsername(email);
        log.info("Loaded user details for email: {}", email);
        Boolean isValid = jwtService.validateToken(token, userDetails);
        if (isValid) {
            log.info("Token is valid for user: {}", email);
            return ResponseEntity.ok("Token is valid");
        } else {
            log.warn("Token is invalid for user: {}", email);
            return ResponseEntity.status(401).body("Token is invalid");
        }
    }

    @GetMapping("/validate-v2")
    public ResponseEntity<String> validateTokenV2(Authentication authentication) {

        log.info("Validating token using Authentication object");
        if (authentication == null || !authentication.isAuthenticated()) {
            log.error("Authentication object is null or not authenticated");
            return ResponseEntity.status(401).body("Token is invalid");
        }
        log.info("Token is valid for user: {}", authentication.getName());
        return ResponseEntity.ok("Token is valid");
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<JwtResponseDto> refreshToken(@RequestParam UUID refreshToken) {
        log.info("Request received to refresh token using refresh token: {}", refreshToken);
        if (refreshTokenRepo.existsRefreshTokenByToken(refreshToken)) {
            log.info("Refresh token found in repository");
            RefreshToken token = refreshTokenRepo.findRefreshToken(refreshToken);
            if (refreshTokenService.isExpired(token)) {
                refreshTokenRepo.delete(token);
                log.warn("Refresh token has expired. Please login again");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            } else {
                log.info("Refresh token is valid. Generating new access token for user: {}", token.getAuthUser().getEmail());
                String email = token.getAuthUser().getEmail();
                String newAccessToken = jwtService.generateAccessToken(email);
                JwtResponseDto jwtResponseDto = new JwtResponseDto();
                jwtResponseDto.setAccessToken(newAccessToken);
                jwtResponseDto.setRefreshToken(refreshToken);
                jwtResponseDto.setUserEmail(email);
                log.info("Returning new access token for user: {}", email);
                return ResponseEntity.ok(jwtResponseDto);
            }
        } else {
            log.warn("Refresh token not found. Please login again");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
    }
}