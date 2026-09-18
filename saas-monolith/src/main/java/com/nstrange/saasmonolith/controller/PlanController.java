package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.service.PlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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

    // 2
    @PostMapping
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<PlanResponse> createTenantPlan(Authentication authentication, @RequestBody PlanRequest request) {
        log.info("Received request to create tenant plan");
        PlanResponse response = planService.createTenantPlan(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 5
    @GetMapping("/platform")
    public ResponseEntity<List<PlanResponse>> getPlatformPlans() {
        log.info("Received request to get platform plans");
        List<PlanResponse> plans = planService.getPlatformPlans();
        return ResponseEntity.status(HttpStatus.OK).body(plans);
    }

    // 6
    @GetMapping
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<PlanResponse>> getTenantPlans(Authentication authentication) {
        log.info("Received request to get tenant plans for user: {}", authentication.getName());
        List<PlanResponse> plans = planService.getTenantPlans(authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(plans);
    }

    // 16
    @GetMapping("/archived")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<PlanResponse>> getArchivedPlans(Authentication authentication) {
        log.info("Received request to get archived plans for user: {}", authentication.getName());
        List<PlanResponse> plans = planService.getTenantArchivedPlans(authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(plans);
    }

    // 8
    @GetMapping("/{planId}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<PlanResponse> getPlanById(Authentication authentication, @PathVariable UUID planId) {
        log.info("Received request to get plan by ID for user: {}", authentication.getName());
        PlanResponse response = planService.getTenantPlanById(authentication.getName(), planId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // 10
    @PatchMapping("/{planId}")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<PlanResponse> updateTenantPlan(Authentication authentication, @PathVariable UUID planId, @RequestBody PlanRequest request) {
        log.info("Received request to update tenant plan for user: {}", authentication.getName());
        PlanResponse response = planService.updateTenantPlan(authentication.getName(), planId, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // 14
    @DeleteMapping("/admin/{planId}/archive")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<PlanResponse> archiveTenantPlan(Authentication authentication, @PathVariable UUID planId) {
        log.info("Received request to archive tenant plan for user: {}", authentication.getName());
        PlanResponse response = planService.archiveTenantPlan(authentication.getName(), planId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // 15
    @PatchMapping("/admin/{planId}/unarchive")
    @PreAuthorize("hasRole('TENANT_ADMIN')")
    public ResponseEntity<PlanResponse> unarchiveTenantPlan(Authentication authentication, @PathVariable UUID planId) {
        log.info("Received request to unarchive tenant plan for user: {}", authentication.getName());
        PlanResponse response = planService.unarchiveTenantPlan(authentication.getName(), planId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}