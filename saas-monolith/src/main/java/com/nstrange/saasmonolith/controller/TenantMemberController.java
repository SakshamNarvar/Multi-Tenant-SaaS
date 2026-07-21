package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.TenantMemberCreateRequest;
import com.nstrange.saasmonolith.dto.TenantMemberResponse;
import com.nstrange.saasmonolith.dto.TenantMemberUpdateRequest;
import com.nstrange.saasmonolith.service.TenantMemberService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    public ResponseEntity<TenantMemberResponse> createTenantMember(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestHeader("X-Tenant-Admin-ID") UUID tenantAdminId, @RequestBody TenantMemberCreateRequest request) {
        TenantMemberResponse response = tenantMemberService.createTenantMember(tenantId, tenantAdminId, request);
        return ResponseEntity.ok(response);
    }

    // only tenant admins can get all tenant members, but any tenant member can get their own details
    @GetMapping
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<List<TenantMemberResponse>> getAllTenantMembers(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestHeader("X-Tenant-Admin-ID") UUID tenantAdminId) {
        return ResponseEntity.ok(tenantMemberService.getAllTenantMembers(tenantId, tenantAdminId));
    }

    // only for testing purposes to get all tenant members across all tenants
//    @GetMapping("/all")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<TenantMemberResponse>> getAll() {
//        return ResponseEntity.ok(tenantMemberService.getAll());
//    }

    // only for testing purposes to get all tenant members across all tenants
//    @GetMapping("/{id}/system")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<TenantMemberResponse> getTenantMember(@PathVariable UUID id) {
//        TenantMemberResponse response = tenantMemberService.getTenantMember(id);
//        if (response == null) {
//            return ResponseEntity.notFound().build();
//        }
//        return ResponseEntity.ok(response);
//    }

    @GetMapping("/{id}/admin")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantMemberResponse> getTenantMemberByAdmin(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestHeader("X-Tenant-Admin-ID") UUID tenantAdminId, @PathVariable UUID id) {
        TenantMemberResponse response = tenantMemberService.getTenantMemberByAdmin(tenantId, tenantAdminId, id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantMemberResponse> getTenantMemberSelf(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestHeader("X-Tenant-Member-ID") UUID tenantMemberId, @PathVariable UUID id) {
        if (!tenantMemberId.equals(id)) {
            return ResponseEntity.status(403).build(); // Forbidden
        }
        TenantMemberResponse response = tenantMemberService.getTenantMemberSelf(tenantId, tenantMemberId, id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<TenantMemberResponse> updateTenantMember(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestHeader("X-Tenant-Admin-ID") UUID tenantAdminId, @PathVariable UUID id, @RequestBody TenantMemberUpdateRequest request) {
        TenantMemberResponse response = tenantMemberService.updateTenantMember(tenantId, tenantAdminId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<Void> deactivateTenantMember(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestHeader("X-Tenant-Admin-ID") UUID tenantAdminId, @PathVariable UUID id) {
        tenantMemberService.deactivateTenantMember(tenantId, tenantAdminId, id);
        return ResponseEntity.noContent().build();
    }

//    @DeleteMapping("/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<Void> deleteTenantMember(@PathVariable UUID id) {
//        tenantMemberService.deleteTenantMember(id);
//        return ResponseEntity.noContent().build();
//    }
}

