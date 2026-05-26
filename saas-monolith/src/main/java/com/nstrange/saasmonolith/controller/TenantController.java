package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.service.TenantService;
import com.nstrange.saasmonolith.service.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TenantController {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;
    @Autowired
    private TenantService tenantService;

    @PostMapping("/auth/v1/first-user-setup")
    public ResponseEntity<FirstUserCreatedDto> firstSignUp(@RequestBody @Valid FirstUserDto userInfoDto) {
        FirstUserCreatedDto createdDto = userDetailsService.initialSignupUser(userInfoDto);
        return ResponseEntity.ok(createdDto);
    }

    @PostMapping("/auth/v1/tenant-signup")
    public ResponseEntity<TenantResponse> tenantSignUp(@RequestBody @Valid TenantCreateRequest tenantDto) {
        TenantResponse response = tenantService.createTenant(tenantDto);
        return ResponseEntity.ok(response);
    }

}
