package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.PlanRequest;
import com.nstrange.saasmonolith.dto.PlanResponse;
import com.nstrange.saasmonolith.entity.Plan;
import com.nstrange.saasmonolith.mapper.PlanMapper;
import com.nstrange.saasmonolith.repository.PlanRepo;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import com.nstrange.saasmonolith.repository.TenantRepo;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PlanService {

    private final PlanRepo planRepo;
    private final PlanMapper planMapper;
    private final TenantRepo tenantRepo;
    private final TenantMemberRepo tenantMemberRepo;

    public PlanService(
            PlanRepo planRepo, PlanMapper planMapper, TenantRepo tenantRepo, TenantMemberRepo tenantMemberRepo
    ) {
        this.planRepo = planRepo;
        this.planMapper = planMapper;
        this.tenantRepo = tenantRepo;
        this.tenantMemberRepo = tenantMemberRepo;
    }

    // 1
    public PlanResponse createPlatformPlan(PlanRequest request) {
        log.info("Creating platform plan with name: {}", request.getName());
        Plan plan = planMapper.toEntity(request);
        Plan savedPlan = planRepo.save(plan);
        log.info("Platform plan created with ID: {}", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }

    // 2
//    public PlanResponse createTenantPlan(UUID tenantId, PlanRequest request) {
//        log.info("Creating tenant plan for tenant ID: {} with name: {}", tenantId, request.getName());
//        Plan plan = planMapper.toEntity(request);
//        plan.setTenant(tenantRepo.findById(tenantId).orElseThrow(() -> new ResourceNotFoundException("Tenant not found")));
//        Plan savedPlan = planRepo.save(plan);
//        log.info("Tenant plan created with ID: {}", savedPlan.getId());
//        return planMapper.toResponse(savedPlan);
//    }

    public PlanResponse createTenantPlan(String tenantMemberEmail, PlanRequest request) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Creating tenant plan for tenant ID: {} with name: {}", tenantId, request.getName());
        Plan plan = planMapper.toEntity(request);
        plan.setTenant(tenantRepo.findById(tenantId).orElseThrow(() -> new ResourceNotFoundException("Tenant not found")));
        Plan savedPlan = planRepo.save(plan);
        log.info("Tenant plan created with ID: {}", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }

    // 3
    public List<PlanResponse> getAllPlans() {
        log.info("Fetching all plans for system admin");
        List<Plan> plans = planRepo.findAll();
        log.info("Found {} plans for system admin", plans.size());
        return plans.stream().map(planMapper::toResponse).toList();
    }

    // 4
    public List<PlanResponse> getPlatformPlansAll() {
        log.info("Fetching all platform plans");
        List<Plan> plans = planRepo.findPlatformPlansAll();
        log.info("Found {} platform plans", plans.size());
        return plans.stream().map(planMapper::toResponse).toList();
    }

    // 5
    public List<PlanResponse> getPlatformPlans() {
        log.info("Fetching platform plans non-archived");
        List<Plan> plans = planRepo.findPlatformPlans();
        log.info("Found {} platform plans with status 'non-archived'", plans.size());
        return plans.stream().map(planMapper::toResponse).toList();
    }

    // 6
//    public List<PlanResponse> getTenantPlans(UUID tenantId) {
//        log.info("Fetching plans for tenant ID: {}", tenantId);
//        List<Plan> plans = planRepo.findByTenant(tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found")));
//        log.info("Found {} plans for tenant ID: {}", plans.size(), tenantId);
//        return plans.stream().map(plan -> {
//            PlanResponse response = new PlanResponse();
//            response.setId(plan.getId());
//            response.setName(plan.getName());
//            response.setPrice(plan.getPrice());
//            response.setBillingCycle(plan.getBillingCycle());
//            response.setIsArchived(plan.getIsArchived());
//            response.setCreatedAt(plan.getCreatedAt());
//            response.setTenant(null);
//            return response;
//        }).toList();
//    }

    // 6
    public List<PlanResponse> getTenantPlans(String tenantMemberEmail) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Fetching plans for tenant ID: {}", tenantId);
        List<Plan> plans = planRepo.findByTenant(tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found")));
        log.info("Found {} plans for tenant ID: {}", plans.size(), tenantId);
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

    // 7
    public PlanResponse getAnyPlan(UUID planId) {
        log.info("Fetching plan with ID: {}", planId);
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        log.info("Found plan with ID: {}", plan.getId());
        return planMapper.toResponse(plan);
    }

//    // 8
//    public PlanResponse getTenantPlanById(UUID tenantId, UUID planId) {
//        log.info("Fetching tenant plan with ID: {}", planId);
//        Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found")), planId);
//        log.info("Found tenant plan with ID: {}", plan.getId());
//        return planMapper.toResponse(plan);
//    }

    // 8
    public PlanResponse getTenantPlanById(String tenantMemberEmail, UUID planId) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Fetching tenant plan with ID: {}", planId);
        Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findById(tenantId).orElseThrow(() -> new RuntimeException("Tenant not found")), planId);
        log.info("Found tenant plan with ID: {}", plan.getId());
        return planMapper.toResponse(plan);
    }

    // 9
    public PlanResponse updateAnyPlan(UUID planId, PlanRequest request) {
        log.info("Updating plan with ID: {}", planId);
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        if (request.getName() != null) {
            plan.setName(request.getName());
            log.info("Updated plan name to: {}", request.getName());
        }
        if (request.getPrice() != null) {
            plan.setPrice(request.getPrice());
            log.info("Updated plan price to: {}", request.getPrice());
        }
        if (request.getBillingCycle() != null) {
            plan.setBillingCycle(request.getBillingCycle());
            log.info("Updated plan billing cycle to: {}", request.getBillingCycle());
        }
        Plan savedPlan = planRepo.save(plan);
        log.info("Plan with ID: {} has been updated", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }

//    // 10
//    public PlanResponse updateTenantPlan(UUID tenantId, UUID planId, PlanRequest request) {
//        log.info("Updating tenant plan with ID: {}", planId);
//        if (!tenantRepo.existsById(tenantId)) {
//            throw new RuntimeException("Tenant not found");
//        } else if (!planRepo.existsById(planId)) {
//            throw new RuntimeException("Plan not found");
//        } else {
//            Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findTenantById(tenantId), planId);
//            if (request.getName() != null) {
//                plan.setName(request.getName());
//                log.info("Updated tenant plan name to: {}", request.getName());
//            }
//            if (request.getPrice() != null) {
//                plan.setPrice(request.getPrice());
//                log.info("Updated tenant plan price to: {}", request.getPrice());
//            }
//            if (request.getBillingCycle() != null) {
//                plan.setBillingCycle(request.getBillingCycle());
//                log.info("Updated tenant plan billing cycle to: {}", request.getBillingCycle());
//            }
//            Plan savedPlan = planRepo.save(plan);
//            log.info("Tenant plan with ID: {} has been updated", savedPlan.getId());
//            return planMapper.toResponse(savedPlan);
//        }
//    }

    // 10
    public PlanResponse updateTenantPlan(String tenantMemberEmail, UUID planId, PlanRequest request) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Updating tenant plan with ID: {}", planId);
        if (!tenantRepo.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found");
        } else if (!planRepo.existsById(planId)) {
            throw new RuntimeException("Plan not found");
        } else {
            Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findTenantById(tenantId), planId);
            if (request.getName() != null) {
                plan.setName(request.getName());
                log.info("Updated tenant plan name to: {}", request.getName());
            }
            if (request.getPrice() != null) {
                plan.setPrice(request.getPrice());
                log.info("Updated tenant plan price to: {}", request.getPrice());
            }
            if (request.getBillingCycle() != null) {
                plan.setBillingCycle(request.getBillingCycle());
                log.info("Updated tenant plan billing cycle to: {}", request.getBillingCycle());
            }
            Plan savedPlan = planRepo.save(plan);
            log.info("Tenant plan with ID: {} has been updated", savedPlan.getId());
            return planMapper.toResponse(savedPlan);
        }
    }

    // 11
    public void hardDeletePlan(UUID planId) {
        log.info("Hard deleting plan with ID: {}", planId);
        planRepo.deleteById(planId);
        log.info("Plan with ID: {} has been hard deleted", planId);
    }

    // 12
    public PlanResponse archivePlan(UUID planId) {
        log.info("Archiving plan with ID: {}", planId);
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        plan.setIsArchived(true);
        Plan savedPlan = planRepo.save(plan);
        log.info("Plan with ID: {} has been archived", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }

    // 13
    public PlanResponse unarchivePlan(UUID planId) {
        log.info("Unarchiving plan with ID: {}", planId);
        Plan plan = planRepo.findById(planId).orElseThrow(() -> new RuntimeException("Plan not found"));
        plan.setIsArchived(false);
        Plan savedPlan = planRepo.save(plan);
        log.info("Plan with ID: {} has been unarchived", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }

//    // 14
//    public PlanResponse archiveTenantPlan(UUID tenantId, UUID planId) {
//        log.info("Archiving tenant plan with ID: {}", planId);
//        Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findTenantById(tenantId), planId);
//        plan.setIsArchived(true);
//        Plan savedPlan = planRepo.save(plan);
//        log.info("Tenant plan with ID: {} has been archived", savedPlan.getId());
//        return planMapper.toResponse(savedPlan);
//    }

    // 14
    public PlanResponse archiveTenantPlan(String tenantMemberEmail, UUID planId) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Archiving tenant plan with ID: {}", planId);
        Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findTenantById(tenantId), planId);
        plan.setIsArchived(true);
        Plan savedPlan = planRepo.save(plan);
        log.info("Tenant plan with ID: {} has been archived", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }

//    // 15
//    public PlanResponse unarchiveTenantPlan(UUID tenantId, UUID planId) {
//        log.info("Unarchiving tenant plan with ID: {}", planId);
//        Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findTenantById(tenantId), planId);
//        plan.setIsArchived(false);
//        Plan savedPlan = planRepo.save(plan);
//        log.info("Tenant plan with ID: {} has been unarchived", savedPlan.getId());
//        return planMapper.toResponse(savedPlan);
//    }

    // 15
    public PlanResponse unarchiveTenantPlan(String tenantMemberEmail, UUID planId) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Unarchiving tenant plan with ID: {}", planId);
        Plan plan = planRepo.findPlanByTenantAndId(tenantRepo.findTenantById(tenantId), planId);
        plan.setIsArchived(false);
        Plan savedPlan = planRepo.save(plan);
        log.info("Tenant plan with ID: {} has been unarchived", savedPlan.getId());
        return planMapper.toResponse(savedPlan);
    }
}