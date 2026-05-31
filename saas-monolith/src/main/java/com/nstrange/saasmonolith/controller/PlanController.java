package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.service.PlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/plans")
public class PlanController {

    private final PlanService planService;

    @Autowired
    public PlanController(PlanService planService) {
        this.planService = planService;
    }

    @PostMapping
    public ResponseEntity<PlanResponse> createPlan(@RequestBody PlanRequest request) {
        PlanResponse response = planService.createPlan(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<PlanResponse>> getAllPlans() {
        List<PlanResponse> plans = planService.getAllPlans();
        return ResponseEntity.ok(plans);
    }

    @GetMapping("/{planId}")
    public ResponseEntity<PlanResponse> getPlan(@PathVariable UUID planId) {
        PlanResponse response = planService.getPlan(planId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{planId}")
    public ResponseEntity<PlanResponse> updatePlan(@PathVariable UUID planId, @RequestBody PlanRequest request) {
        PlanResponse response = planService.updatePlan(planId, request);
        return ResponseEntity.ok(response);
    }

    // Only for development/testing
    @DeleteMapping("/{planId}")
    public ResponseEntity<Void> hardDeletePlan(@PathVariable UUID planId) {
        planService.hardDeletePlan(planId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{planId}/archive")
    public ResponseEntity<PlanResponse> archivePlan(@PathVariable UUID planId) {
        PlanResponse response = planService.archivePlan(planId);
        return ResponseEntity.ok(response);
    }
}
