package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.service.PlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/plan/v1")
public class PlanController {

    private final PlanService planService;

    public PlanController(PlanService planService) {
        this.planService = planService;
    }

//    // 2
//    @PostMapping
//    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
//    public ResponseEntity<PlanResponse> createTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestBody PlanRequest request) {
//        log.info("Received request to create tenant plan for tenantId {}: {}", tenantId, request);
//        PlanResponse response = planService.createTenantPlan(tenantId, request);
//        return ResponseEntity.ok(response);
//    }

    // 2
    @PostMapping
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<PlanResponse> createTenantPlan(Authentication authentication, @RequestBody PlanRequest request) {
        log.info("Received request to create tenant plan");
        PlanResponse response = planService.createTenantPlan(authentication.getName(), request);
        return ResponseEntity.ok(response);
    }

    // 5
    @GetMapping("/platform")
    public ResponseEntity<List<PlanResponse>> getPlatformPlans() {
        log.info("Received request to get platform plans");
        List<PlanResponse> plans = planService.getPlatformPlans();
        return ResponseEntity.ok(plans);
    }

//    // 6
//    @GetMapping
//    @PreAuthorize("hasRole('TENANT_VIEWER')")
//    public ResponseEntity<List<PlanResponse>> getTenantPlans(@RequestHeader("X-Tenant-ID") UUID tenantId) {
//        log.info("Received request to get tenant plans for tenantId {}", tenantId);
//        List<PlanResponse> plans = planService.getTenantPlans(tenantId);
//        return ResponseEntity.ok(plans);
//    }

    // 6
    @GetMapping
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<PlanResponse>> getTenantPlans(Authentication authentication) {
        List<PlanResponse> plans = planService.getTenantPlans(authentication.getName());
        return ResponseEntity.ok(plans);
    }

//    // 8
//    @GetMapping("/{planId}")
//    @PreAuthorize("hasRole('TENANT_VIEWER')")
//    public ResponseEntity<PlanResponse> getTenantPlanById(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId) {
//        log.info("Received request to get tenant plan with ID: {}", planId);
//        PlanResponse response = planService.getTenantPlanById(tenantId, planId);
//        return ResponseEntity.ok(response);
//    }

    // 8
    @GetMapping("/{planId}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<PlanResponse> getTenantPlanById(Authentication authentication, @PathVariable UUID planId) {
        PlanResponse response = planService.getTenantPlanById(authentication.getName(), planId);
        return ResponseEntity.ok(response);
    }


//    // 10
//    @PatchMapping("/{planId}")
//    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
//    public ResponseEntity<PlanResponse> updateTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId, @RequestBody PlanRequest request) {
//        log.info("Received request to update tenant plan for tenantId {}", tenantId);
//        PlanResponse response = planService.updateTenantPlan(tenantId, planId, request);
//        return ResponseEntity.ok(response);
//    }

    // 10
    @PatchMapping("/{planId}")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<PlanResponse> updateTenantPlan(Authentication authentication, @PathVariable UUID planId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.updateTenantPlan(authentication.getName(), planId, request);
        return ResponseEntity.ok(response);
    }


//    // 14
//    @DeleteMapping("/admin/{planId}/archive")
//    @PreAuthorize("hasRole('TENANT_ADMIN')")
//    public ResponseEntity<PlanResponse> archiveTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId) {
//        log.info("Received request to archive tenant plan for tenantId: {}, planId: {}", tenantId, planId);
//        PlanResponse response = planService.archiveTenantPlan(tenantId, planId);
//        return ResponseEntity.ok(response);
//    }

    // 14
    @DeleteMapping("/admin/{planId}/archive")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<PlanResponse> archiveTenantPlan(Authentication authentication, @PathVariable UUID planId) {
        PlanResponse response = planService.archiveTenantPlan(authentication.getName(), planId);
        return ResponseEntity.ok(response);
    }

//    // 15
//    @PatchMapping("/admin/{planId}/unarchive")
//    @PreAuthorize("hasRole('TENANT_ADMIN')")
//    public ResponseEntity<PlanResponse> unarchiveTenantPlan(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID planId) {
//        log.info("Received request to unarchive tenant plan for tenantId: {}, planId: {}", tenantId, planId);
//        PlanResponse response = planService.unarchiveTenantPlan(tenantId, planId);
//        return ResponseEntity.ok(response);
//    }

    // 15
    @PatchMapping("/admin/{planId}/unarchive")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<PlanResponse> unarchiveTenantPlan(Authentication authentication, @PathVariable UUID planId) {
        PlanResponse response = planService.unarchiveTenantPlan(authentication.getName(), planId);
        return ResponseEntity.ok(response);
    }
}
