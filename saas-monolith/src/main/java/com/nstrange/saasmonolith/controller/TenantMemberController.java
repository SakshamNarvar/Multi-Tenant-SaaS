package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.TenantMemberRequest;
import com.nstrange.saasmonolith.dto.TenantMemberResponse;
import com.nstrange.saasmonolith.service.TenantMemberService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tenant-members")
public class TenantMemberController {

    private final TenantMemberService tenantMemberService;

    public TenantMemberController(TenantMemberService tenantMemberService) {
        this.tenantMemberService = tenantMemberService;
    }

    @PostMapping
    public ResponseEntity<TenantMemberResponse> createTenantMember(@RequestBody TenantMemberRequest request) {
        TenantMemberResponse response = tenantMemberService.createTenantMember(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TenantMemberResponse>> getAllTenantMembers() {
        return ResponseEntity.ok(tenantMemberService.getAllTenantMembers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantMemberResponse> getTenantMember(@PathVariable UUID id) {
        TenantMemberResponse response = tenantMemberService.getTenantMember(id);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TenantMemberResponse> updateTenantMember(@PathVariable UUID id, @RequestBody TenantMemberRequest request) {
        TenantMemberResponse response = tenantMemberService.updateTenantMember(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenantMember(@PathVariable UUID id) {
        tenantMemberService.deleteTenantMember(id);
        return ResponseEntity.noContent().build();
    }
}

