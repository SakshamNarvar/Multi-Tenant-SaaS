package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.AuthUserResponse;
//import com.nstrange.saasmonolith.dto.AuthUserRequest;
import com.nstrange.saasmonolith.service.AuthUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

//import java.util.List;
//import java.util.UUID;

@RestController
@RequestMapping("/auth-users")
public class AuthUserController {

    private final AuthUserService authUserService;

    public AuthUserController(AuthUserService authUserService) {
        this.authUserService = authUserService;
    }

    @PostMapping("/create-platform-admin")
    public ResponseEntity<AuthUserResponse> createPlatformAdminAuthUser(@RequestHeader String email, @RequestHeader String secureKey) {
        if (!"narvar007".equals(secureKey)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        AuthUserResponse response = authUserService.createPlatformAdminAuthUser(email);
        return ResponseEntity.status(201).body(response);
    }
}