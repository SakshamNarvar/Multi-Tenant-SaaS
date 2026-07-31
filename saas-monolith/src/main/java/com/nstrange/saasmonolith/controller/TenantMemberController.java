package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.TenantMemberCreateRequest;
import com.nstrange.saasmonolith.dto.TenantMemberResponse;
import com.nstrange.saasmonolith.dto.TenantMemberUpdateRequest;
import com.nstrange.saasmonolith.entity.AuthUser;
import com.nstrange.saasmonolith.service.TenantMemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/tenant-member/v1")
public class TenantMemberController {

    private final TenantMemberService tenantMemberService;

    public TenantMemberController(TenantMemberService tenantMemberService) {
        this.tenantMemberService = tenantMemberService;
    }

    @PostMapping
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantMemberResponse> createTenantMember(Authentication authentication, @RequestBody TenantMemberCreateRequest request) {
        log.info("Received request to create tenant member: {}", request);
        TenantMemberResponse response = tenantMemberService.createTenantMember(authentication.getName(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<List<TenantMemberResponse>> getAllTenantMembers(Authentication authentication) {
        log.info("Received request to get all tenant members for user: {}", authentication.getName());
        return ResponseEntity.ok(tenantMemberService.getAllTenantMembers(authentication.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantMemberResponse> getTenantMemberByAdmin(Authentication authentication, @PathVariable UUID id) {
        log.info("Received request to get tenant member with ID: {}", id);
        TenantMemberResponse response = tenantMemberService.getTenantMemberByAdmin(authentication.getName(), id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<TenantMemberResponse> getTenantMemberSelf(Authentication authentication) {
        log.info("Received request to get self tenant member for user: {}", authentication.getName());
        TenantMemberResponse response = tenantMemberService.getTenantMemberSelf(authentication.getName());
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantMemberResponse> updateTenantMember(Authentication authentication, @PathVariable UUID id, @RequestBody TenantMemberUpdateRequest request) {
        log.info("Received request to update tenant member with ID: {}", id);
        TenantMemberResponse response = tenantMemberService.updateTenantMember(authentication.getName(), id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<String> deactivateTenantMember(Authentication authentication, @PathVariable UUID id) {
        log.info("Received request to deactivate tenant member with ID: {}", id);
        tenantMemberService.deactivateTenantMember(authentication.getName(), id);
        return ResponseEntity.status(200).body("Tenant member deactivated successfully");
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<AuthUser> activateTenantMember(Authentication authentication, @PathVariable UUID id) {
        log.info("Received request to activate tenant member with ID: {}", id);
        AuthUser authUser = tenantMemberService.activateTenantMember(authentication.getName(), id);
        return ResponseEntity.ok(authUser);
    }
}