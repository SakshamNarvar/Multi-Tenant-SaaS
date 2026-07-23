package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.entity.TenantStatus;
import com.nstrange.saasmonolith.service.TenantService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
@RestController
@RequestMapping("/v1/tenant")
public class TenantController {

    private final TenantService tenantService;
//    private final ObjectMapper objectMapper;

    public TenantController(
            TenantService tenantService
//            ,ObjectMapper objectMapper
    ) {
        this.tenantService = tenantService;
//        this.objectMapper = objectMapper;
    }

    @PostMapping("/tenant-signup")
    public ResponseEntity<TenantResponse> tenantSignup(@RequestBody @Valid TenantCreateRequest tenantDto) {
        log.info("Received tenant signup request for tenant: {}", tenantDto.getName());
        TenantResponse response = tenantService.createTenant(tenantDto);
        return ResponseEntity.ok(response);
    }

//    @GetMapping("/{tenantId}")
//    public ResponseEntity<TenantResponse> getTenantDetails(@PathVariable UUID tenantId) {
//        log.info("Received request to get details for tenant ID: {}", tenantId);
//        TenantResponse response = tenantService.getTenantDetails(tenantId);
//        return ResponseEntity.ok(response);
//    }

    @GetMapping("/{tenantId}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<TenantResponse> getTenantDetails(Authentication authentication) {
        TenantResponse response = tenantService.getTenantDetails(authentication.getName());
        return ResponseEntity.ok(response);
    }

//    @PatchMapping("/{tenantId}")
//    @PreAuthorize("hasRole('TENANT_ADMIN')")
//    public ResponseEntity<TenantResponse> updateTenantDetails(@PathVariable UUID tenantId, @RequestBody @Valid TenantUpdateRequest tenantDto) {
//        log.info("Received request to update tenant ID: {} with data: {}", tenantId, toJson(tenantDto));
//        TenantResponse response = tenantService.updateTenant(tenantId, tenantDto);
//        return ResponseEntity.ok(response);
//    }

    @PatchMapping("/{tenantId}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantResponse> updateTenantDetails(Authentication authentication, @RequestBody @Valid TenantUpdateRequest tenantDto) {
        TenantResponse response = tenantService.updateTenant(authentication.getName(), tenantDto);
        return ResponseEntity.ok(response);
    }

//    @GetMapping("/v1")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<TenantResponse>> getAllTenants() {
//        log.info("Received request to get all tenants");
//        return ResponseEntity.ok(tenantService.getAllTenants());
//    }
//
//    @PatchMapping("/v1/{tenantId}/status")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<String> updateTenantStatus(@PathVariable UUID tenantId, @RequestBody @Valid TenantStatus status) {
//        log.info("Received request to update status for tenant ID: {} to {}", tenantId, status);
//        tenantService.updateTenantStatus(tenantId, status);
//        return ResponseEntity.ok("Tenant status updated successfully.");
//    }
//
//    @DeleteMapping("/v1/{tenantId}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<Void> deleteTenant(@PathVariable UUID tenantId) {
//        log.info("Received request to delete tenant ID: {}", tenantId);
//        tenantService.deleteTenant(tenantId);
//        return ResponseEntity.noContent().build();
//    }
//
//    private String toJson(Object obj) {
//        try {
//            return objectMapper.writeValueAsString(obj);
//        } catch (Exception e) {
//            return "error: " + e.getMessage();
//        }
//    }
}