package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.TenantCreateRequest;
import com.nstrange.saasmonolith.dto.TenantResponse;
import com.nstrange.saasmonolith.dto.TenantUpdateRequest;
import com.nstrange.saasmonolith.service.TenantService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/tenant/v1")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping("/tenant-signup")
    public ResponseEntity<TenantResponse> tenantSignup(@RequestBody @Valid TenantCreateRequest tenantDto) {
        log.info("Received tenant signup request for tenant: {}", tenantDto.getName());
        TenantResponse response = tenantService.createTenant(tenantDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<TenantResponse> getTenantDetails(Authentication authentication) {
        log.info("Received request to get tenant details for user: {}", authentication.getName());
        TenantResponse response = tenantService.getTenantDetails(authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantResponse> updateTenantDetails(Authentication authentication, @RequestBody @Valid TenantUpdateRequest tenantDto) {
        log.info("Received request to update tenant details for user: {}", authentication.getName());
        TenantResponse response = tenantService.updateTenant(authentication.getName(), tenantDto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}