package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.entity.Plan;
import com.nstrange.saasmonolith.mapper.PlanMapper;
import com.nstrange.saasmonolith.repository.PlanRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PlanService {

    private final PlanRepo planRepo;
    private final PlanMapper planMapper;

    public PlanService(PlanRepo planRepo, PlanMapper planMapper) {
        this.planRepo = planRepo;
        this.planMapper = planMapper;
    }

    public PlanResponse createPlan(PlanRequest request) {
        Plan plan = planMapper.toEntity(request);
        Plan savedPlan = planRepo.save(plan);
        return planMapper.toResponse(savedPlan);
    }

    public PlanResponse getPlan(UUID planId) {
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        return planMapper.toResponse(plan);
    }

    public List<PlanResponse> getAllPlans() {
        List<Plan> plans = planRepo.findAll();
        return plans.stream().map(plan -> {
            PlanResponse response = new PlanResponse();
            response.id = plan.getId();
            response.name = plan.getName();
            response.price = plan.getPrice();
            response.billingCycle = plan.getBillingCycle();
            response.isArchived = plan.getIsArchived();
            response.tenantId = plan.getTenant() != null ? plan.getTenant().getId() : null;
            return response;
        }).toList();
    }

    public PlanResponse updatePlan(UUID planId, PlanRequest request) {
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        if (request.name != null) {
            plan.setName(request.name);
        }
        if (request.price != null) {
            plan.setPrice(request.price);
        }
        if (request.billingCycle != null) {
            plan.setBillingCycle(request.billingCycle);
        }
        Plan savedPlan = planRepo.save(plan);
        return planMapper.toResponse(savedPlan);
    }

    public void hardDeletePlan(UUID planId) {
        planRepo.deleteById(planId);
    }

    public PlanResponse archivePlan(UUID planId) {
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        plan.setIsArchived(true);
        Plan savedPlan = planRepo.save(plan);
        return planMapper.toResponse(savedPlan);
    }
}
