package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.AuthUserResponse;
import com.nstrange.saasmonolith.dto.AuthUserRequest;
import com.nstrange.saasmonolith.service.AuthUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/auth-users")
public class AuthUserController {

    private final AuthUserService authUserService;

    public AuthUserController(AuthUserService authUserService) {
        this.authUserService = authUserService;
    }

//    @PostMapping
//    public ResponseEntity<AuthUserResponse> createAuthUser(@RequestBody AuthUserRequest request) {
//        AuthUserResponse response = authUserService.createAuthUser(request);
//        return ResponseEntity.ok(response);
//    }
//
//    @GetMapping
//    public ResponseEntity<List<AuthUserResponse>> getAllAuthUsers() {
//        return ResponseEntity.ok(authUserService.getAllAuthUsers());
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<AuthUserResponse> getAuthUser(@PathVariable UUID id) {
//        AuthUserResponse response = authUserService.getAuthUser(id);
//        if (response == null) {
//            return ResponseEntity.notFound().build();
//        }
//        return ResponseEntity.ok(response);
//    }

//    @PatchMapping("/{id}")
//    public ResponseEntity<AuthUserResponse> updateAuthUser(@PathVariable UUID id, @RequestBody AuthUserRequest request) {
//        AuthUserResponse response = authUserService.updateAuthUser(id, request);
//        return ResponseEntity.ok(response);
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteAuthUser(@PathVariable UUID id) {
//        authUserService.deleteAuthUser(id);
//        return ResponseEntity.noContent().build();
//    }

    @PostMapping("/create-platform-admin")
    public ResponseEntity<AuthUserResponse> createPlatformAdminAuthUser(@RequestHeader String email, @RequestHeader String secureKey) {
        if (!"narvar007".equals(secureKey)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        AuthUserResponse response = authUserService.createPlatformAdminAuthUser(email);
        return ResponseEntity.status(201).body(response);
    }
}