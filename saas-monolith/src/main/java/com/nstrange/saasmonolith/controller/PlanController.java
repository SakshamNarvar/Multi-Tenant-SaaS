package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.service.PlanService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/plans")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping("/platform")
    @PreAuthorize("hasRole('ADMIN')") // Only allow platform admins to access this endpoint
    public ResponseEntity<PlanResponse> createPlatformPlan(@RequestBody PlanRequest request) {
        PlanResponse response = planService.createPlan(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasRole('TENANT_DEVELOPER')") // Only allow platform admins to access this endpoint
    public ResponseEntity<PlanResponse> createTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.createTenantPlan(tenantId, request);
        return ResponseEntity.ok(response);
    }

    // only for developer
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')") // Only allow platform admins to access this endpoint
    public ResponseEntity<List<PlanResponse>> getAllPlans() {
        List<PlanResponse> plans = planService.getAllPlans();
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/platform")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PlanResponse>> getPlatformPlans() {
        List<PlanResponse> plans = planService.getPlatformPlans();
        return ResponseEntity.ok(plans);
    }

    @GetMapping
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<PlanResponse>> getTenantPlans(@RequestHeader("X-Tenant-ID") UUID tenantId) {
        List<PlanResponse> plans = planService.getTenantPlans(tenantId);
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/{planId}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<PlanResponse> getTenantPlanById(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId) {
        PlanResponse response = planService.getTenantPlanById(tenantId, planId);
        return ResponseEntity.ok(response);
    }

    // only for developer
    @GetMapping("/admin/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> getPlan(@PathVariable UUID planId) {
        PlanResponse response = planService.getPlan(planId);
        return ResponseEntity.ok(response);
    }

    // only for developer
    @PatchMapping("/admin/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> updatePlan(@PathVariable UUID planId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.updatePlan(planId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{planId}")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<PlanResponse> updateTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.updateTenantPlan(tenantId, planId, request);
        return ResponseEntity.ok(response);
    }

    // Only for developer
    @DeleteMapping("/admin/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> hardDeletePlan(@PathVariable UUID planId) {
        planService.hardDeletePlan(planId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/admin/{planId}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> archivePlan(@PathVariable UUID planId) {
        PlanResponse response = planService.archivePlan(planId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/admin/{planId}/unarchive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> unarchivePlan(@PathVariable UUID planId) {
        PlanResponse response = planService.unarchivePlan(planId);
        return ResponseEntity.ok(response);
    }
}
