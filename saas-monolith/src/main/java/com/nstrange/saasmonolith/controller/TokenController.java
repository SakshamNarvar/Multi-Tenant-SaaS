package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.JwtResponseDto;
import com.nstrange.saasmonolith.dto.LoginRequestDto;
import com.nstrange.saasmonolith.dto.RenewJwtRequestDto;
import com.nstrange.saasmonolith.entity.RefreshToken;
import com.nstrange.saasmonolith.repository.RefreshTokenRepo;
import com.nstrange.saasmonolith.service.JwtService;
import com.nstrange.saasmonolith.service.RefreshTokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@Slf4j
@RequestMapping("/auth/v1")
public class TokenController {

    private final AuthenticationManager authenticationManager;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;
    private final RefreshTokenRepo refreshTokenRepo;

    public TokenController(
            AuthenticationManager authenticationManager,
            RefreshTokenService refreshTokenService,
            JwtService jwtService,
            RefreshTokenRepo refreshTokenRepo
    ) {
        this.authenticationManager = authenticationManager;
        this.refreshTokenService = refreshTokenService;
        this.jwtService = jwtService;
        this.refreshTokenRepo = refreshTokenRepo;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDto> authenticateAndGetToken(@RequestBody LoginRequestDto loginRequestDto) {
        String email = loginRequestDto.getEmail();
        log.info("Received login request for user: {}", email);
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
        jwtResponseDto.setRole(refreshToken.getAuthUser().getRole().name());
        log.info("Returning JWT response for user: {}", email);

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(jwtResponseDto);
    }

    @GetMapping("/validate-token")
    public ResponseEntity<String> validateToken(Authentication authentication) {
        log.info("Received request to validate token.");
        log.info("Validating token using Authentication object");
        if (authentication == null || !authentication.isAuthenticated()) {
            log.error("Authentication object is null or not authenticated");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token is invalid");
        }
        log.info("Token is valid for user: {}", authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body("Token is valid");
    }

    /*@PostMapping("/refresh-token")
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
                return ResponseEntity.status(HttpStatus.OK).body(jwtResponseDto);
            }
        } else {
            log.warn("Refresh token not found. Please login again");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
    }*/

    @PostMapping("/renew-jwt")
    public ResponseEntity<JwtResponseDto> renewJwtToken(@RequestBody RenewJwtRequestDto dto) {
        log.info("Request received to renew JWT using refresh token: {}", dto.refreshToken);
        if (refreshTokenRepo.existsRefreshTokenByToken(dto.refreshToken)) {
            log.info("Refresh token found in repository");
            RefreshToken token = refreshTokenRepo.findRefreshToken(dto.refreshToken);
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
                jwtResponseDto.setRefreshToken(dto.refreshToken);
                jwtResponseDto.setUserEmail(email);
                jwtResponseDto.setRole(token.getAuthUser().getRole().name());
                log.info("Returning new access token for user: {}", email);
                return ResponseEntity.status(HttpStatus.OK).body(jwtResponseDto);
            }
        } else {
            log.warn("Refresh token not found. Please login again");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestParam UUID refreshToken) {
        log.info("Request received to logout using refresh token: {}", refreshToken);
        if (refreshTokenRepo.existsRefreshTokenByToken(refreshToken)) {
            log.info("Refresh token found in repository. Deleting refresh token.");
            RefreshToken token = refreshTokenRepo.findRefreshToken(refreshToken);
            refreshTokenRepo.delete(token);
            log.info("Refresh token deleted successfully. User logged out.");
            return ResponseEntity.status(HttpStatus.OK).body("Logged out successfully");
        } else {
            log.warn("Refresh token not found. Cannot logout. Please login again");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token not found. Cannot logout. Please login again");
        }
    }
}