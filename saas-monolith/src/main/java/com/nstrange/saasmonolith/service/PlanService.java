package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.entity.Plan;
import com.nstrange.saasmonolith.mapper.PlanMapper;
import com.nstrange.saasmonolith.repository.PlanRepo;
import com.nstrange.saasmonolith.repository.TenantRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PlanService {

    private final PlanRepo planRepo;
    private final PlanMapper planMapper;
    private final TenantRepo tenantRepo;

    public PlanService(PlanRepo planRepo, PlanMapper planMapper, TenantRepo tenantRepo) {
        this.planRepo = planRepo;
        this.planMapper = planMapper;
        this.tenantRepo = tenantRepo;
    }

    public PlanResponse createPlan(PlanRequest request) {
        Plan plan = planMapper.toEntity(request);
        Plan savedPlan = planRepo.save(plan);
        return planMapper.toResponse(savedPlan);
    }

    public PlanResponse createTenantPlan(UUID tenantId, PlanRequest request) {
        Plan plan = planMapper.toEntity(request);
        plan.setTenant(tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found")));
        Plan savedPlan = planRepo.save(plan);
        return planMapper.toResponse(savedPlan);
    }

    public List<PlanResponse> getTenantPlans(UUID tenantId) {
        List<Plan> plans = planRepo.findByTenant(tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found")));
        return plans.stream().map(plan -> {
            PlanResponse response = new PlanResponse();
            response.setId(plan.getId());
            response.setName(plan.getName());
            response.setPrice(plan.getPrice());
            response.setBillingCycle(plan.getBillingCycle());
            response.setIsArchived(plan.getIsArchived());
            response.setCreatedAt(plan.getCreatedAt());
            response.setTenant(null);
            return response;
        }).toList();
    }

    public PlanResponse getPlan(UUID planId) {
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        return planMapper.toResponse(plan);
    }

    public PlanResponse getTenantPlanById(UUID tenantId, UUID planId) {
        Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found")), planId);
        return planMapper.toResponse(plan);
    }

    public List<PlanResponse> getAllPlans() {
        List<Plan> plans = planRepo.findAll();
        return plans.stream().map(plan -> {
            PlanResponse response = new PlanResponse();
            response.setId(plan.getId());
            response.setName(plan.getName());
            response.setPrice(plan.getPrice());
            response.setBillingCycle(plan.getBillingCycle());
            response.setIsArchived(plan.getIsArchived());
            response.setCreatedAt(plan.getCreatedAt());
            response.setTenant(plan.getTenant() != null ? plan.getTenant().getId() : null);
            return response;
        }).toList();
    }

    public PlanResponse updatePlan(UUID planId, PlanRequest request) {
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        if (request.getName() != null) {
            plan.setName(request.getName());
        }
        if (request.getPrice() != null) {
            plan.setPrice(request.getPrice());
        }
        if (request.getBillingCycle() != null) {
            plan.setBillingCycle(request.getBillingCycle());
        }
        Plan savedPlan = planRepo.save(plan);
        return planMapper.toResponse(savedPlan);
    }

    public PlanResponse updateTenantPlan(UUID tenantId, UUID planId, PlanRequest request) {
        if (!tenantRepo.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found");
        } else if (!planRepo.existsById(planId)) {
            throw new RuntimeException("Plan not found");
        } else {
            Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findTenantById(tenantId), planId);
            if (request.getName() != null) {
                plan.setName(request.getName());
            }
            if (request.getPrice() != null) {
                plan.setPrice(request.getPrice());
            }
            if (request.getBillingCycle() != null) {
                plan.setBillingCycle(request.getBillingCycle());
            }
            Plan savedPlan = planRepo.save(plan);
            return planMapper.toResponse(savedPlan);
        }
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
