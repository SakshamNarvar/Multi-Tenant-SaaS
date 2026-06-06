package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.AuthUserCreateRequest;
import com.nstrange.saasmonolith.dto.AuthUserResponse;
import com.nstrange.saasmonolith.dto.AuthUserUpdateRequest;
import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.repository.AuthUserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AuthUserService {

    private final AuthUserRepo authUserRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthUserService(AuthUserRepo authUserRepo, PasswordEncoder passwordEncoder) {
        this.authUserRepo = authUserRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthUserResponse createAuthUser(AuthUserCreateRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (authUserRepo.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Auth user with this email already exists.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        AuthUser authUser = new AuthUser();
        authUser.setEmail(request.getEmail());
        authUser.setPlainPassword(request.getPassword());
        authUser.setPassword(passwordEncoder.encode(request.getPassword()));

        AuthUser savedAuthUser = authUserRepo.save(authUser);
        return mapToResponse(savedAuthUser);
    }

    public List<AuthUserResponse> getAllAuthUsers() {
        return authUserRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AuthUserResponse getAuthUser(UUID id) {
        return authUserRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public AuthUserResponse updateAuthUser(UUID id, AuthUserUpdateRequest request) {
        AuthUser authUser = authUserRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Auth user not found"));

        if (request.getEmail() != null) {
            if (!request.getEmail().equals(authUser.getEmail()) && authUserRepo.existsByEmail(request.getEmail())) {
                throw new IllegalArgumentException("Auth user with this email already exists.");
            }
            authUser.setEmail(request.getEmail());
        }

        if (request.getPassword() != null) {
            authUser.setPlainPassword(request.getPassword());
            authUser.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        AuthUser savedAuthUser = authUserRepo.save(authUser);
        return mapToResponse(savedAuthUser);
    }

    public void deleteAuthUser(UUID id) {
        authUserRepo.deleteById(id);
    }

    private AuthUserResponse mapToResponse(AuthUser authUser) {
        AuthUserResponse response = new AuthUserResponse();
        response.setId(authUser.getId());
        response.setEmail(authUser.getEmail());
        response.setPlainPassword(authUser.getPlainPassword());
        return response;
    }
}

