//package com.nstrange.saasmonolith.controller;
//
//import com.nstrange.saasmonolith.dto.PlanRequest;
//import com.nstrange.saasmonolith.dto.PlanResponse;
//import com.nstrange.saasmonolith.service.PlanService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//import java.util.UUID;
//
//@Slf4j
//@RestController
//@RequestMapping("/plan-system-admin")
//public class PlanSysAdminController {
//
//    private final PlanService planService;
//
//    public PlanSysAdminController(PlanService planService) {
//        this.planService = planService;
//    }
//
//    // 1
//    @PostMapping("/platform")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<PlanResponse> createPlatformPlan(@RequestBody PlanRequest request) {
//        log.info("Received request to create platform plan: {}", request);
//        PlanResponse response = planService.createPlatformPlan(request);
//        return ResponseEntity.ok(response);
//    }
//
//    // 3
//    @GetMapping("/all")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<PlanResponse>> getAllPlans() {
//        log.info("Received request to get all plans");
//        List<PlanResponse> plans = planService.getAllPlans();
//        return ResponseEntity.ok(plans);
//    }
//
//    // 4
//    @GetMapping("/platform")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<PlanResponse>> getPlatformPlansAll() {
//        log.info("Received request to get all platform plans");
//        List<PlanResponse> plans = planService.getPlatformPlansAll();
//        return ResponseEntity.ok(plans);
//    }
//
//    // 7
//    @GetMapping("/{planId}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<PlanResponse> getAnyPlan(@PathVariable UUID planId) {
//        log.info("Received request to get plan with ID: {}", planId);
//        PlanResponse response = planService.getAnyPlan(planId);
//        return ResponseEntity.ok(response);
//    }
//
//    // 9
//    @PatchMapping("/{planId}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<PlanResponse> updateAnyPlan(@PathVariable UUID planId, @RequestBody PlanRequest request) {
//        log.info("Received request to update plan with ID: {}", planId);
//        PlanResponse response = planService.updateAnyPlan(planId, request);
//        return ResponseEntity.ok(response);
//    }
//
//    // 11
//    @DeleteMapping("/{planId}/hard-delete")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<Void> hardDeletePlan(@PathVariable UUID planId) {
//        log.info("Received request to hard delete plan with ID: {}", planId);
//        planService.hardDeletePlan(planId);
//        return ResponseEntity.noContent().build();
//    }
//
//    // 12
//    @DeleteMapping("/{planId}/archive")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<PlanResponse> archivePlan(@PathVariable UUID planId) {
//        log.info("Received request to archive plan with ID: {}", planId);
//        PlanResponse response = planService.archivePlan(planId);
//        return ResponseEntity.ok(response);
//    }
//
//    // 13
//    @PatchMapping("/{planId}/unarchive")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<PlanResponse> unarchivePlan(@PathVariable UUID planId) {
//        log.info("Received request to unarchive plan with ID: {}", planId);
//        PlanResponse response = planService.unarchivePlan(planId);
//        return ResponseEntity.ok(response);
//    }
//}