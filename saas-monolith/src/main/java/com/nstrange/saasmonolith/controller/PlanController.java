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

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')") // Only allow platform admins to access this endpoint
    public ResponseEntity<PlanResponse> createPlan(@RequestBody PlanRequest request) {
        PlanResponse response = planService.createPlan(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/tenant")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')") // Only allow platform admins to access this endpoint
    public ResponseEntity<PlanResponse> createTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.createTenantPlan(tenantId, request);
        return ResponseEntity.ok(response);
    }

    // only for developer
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')") // Only allow platform admins to access this endpoint
    public ResponseEntity<List<PlanResponse>> getAllPlans() {
        List<PlanResponse> plans = planService.getAllPlans();
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/tenant")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<PlanResponse>> getTenantPlans(@RequestHeader("X-Tenant-ID") UUID tenantId) {
        List<PlanResponse> plans = planService.getTenantPlans(tenantId);
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/tenant/{planId}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<PlanResponse> getTenantPlanById(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId) {
        PlanResponse response = planService.getTenantPlanById(tenantId, planId);
        return ResponseEntity.ok(response);
    }

    // only for developer
    @GetMapping("/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> getPlan(@PathVariable UUID planId) {
        PlanResponse response = planService.getPlan(planId);
        return ResponseEntity.ok(response);
    }

    // only for developer
    @PatchMapping("/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlanResponse> updatePlan(@PathVariable UUID planId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.updatePlan(planId, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{planId}/update")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<PlanResponse> updateTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.updateTenantPlan(tenantId, planId, request);
        return ResponseEntity.ok(response);
    }

    // Only for developer
    @DeleteMapping("/{planId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> hardDeletePlan(@PathVariable UUID planId) {
        planService.hardDeletePlan(planId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{planId}/archive")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<PlanResponse> archivePlan(@PathVariable UUID planId) {
        PlanResponse response = planService.archivePlan(planId);
        return ResponseEntity.ok(response);
    }
}
