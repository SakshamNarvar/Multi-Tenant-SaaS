package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.service.TenantService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
@RestController
@RequestMapping("/tenant")
public class TenantController {

//    private final AuthUserServiceImpl userDetailsService;
    private final TenantService tenantService;
    private final ObjectMapper objectMapper;

    public TenantController(TenantService tenantService, ObjectMapper objectMapper) {
//        this.userDetailsService = userDetailsService;
        this.tenantService = tenantService;
        this.objectMapper = objectMapper;
    }

    @PostMapping("/v1/tenant-signup")
    public ResponseEntity<TenantResponse> tenantSignup(@RequestBody @Valid TenantCreateRequest tenantDto) {
        log.info("Received tenant signup request for tenant: {} with data: {}", tenantDto.getName(), toJson(tenantDto));
        TenantResponse response = tenantService.createTenant(tenantDto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/v1/{tenantId}")
    public ResponseEntity<TenantResponse> getTenantDetails(@PathVariable UUID tenantId) {
        log.info("Received request to get details for tenant ID: {}", tenantId);
        TenantResponse response = tenantService.getTenantDetails(tenantId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/v1/{tenantId}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantResponse> updateTenantDetails(@PathVariable UUID tenantId, @RequestBody @Valid TenantUpdateRequest tenantDto) {
        log.info("Received request to update tenant ID: {} with data: {}", tenantId, toJson(tenantDto));
        TenantResponse response = tenantService.updateTenant(tenantId, tenantDto);
        return ResponseEntity.ok(response);
    }

    // only for developer
    @GetMapping("/v1")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<TenantResponse>> getAllTenants() {
        log.info("Received request to get all tenants");
        return ResponseEntity.ok(tenantService.getAllTenants());
    }

    // only for developer
    @DeleteMapping("/v1/{tenantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTenant(@PathVariable UUID tenantId) {
        log.info("Received request to delete tenant ID: {}", tenantId);
        tenantService.deleteTenant(tenantId);
        return ResponseEntity.noContent().build();
    }

    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "error: " + e.getMessage();
        }
    }

}
