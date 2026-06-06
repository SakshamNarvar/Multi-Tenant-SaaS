package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.SubscriptionCreateRequest;
import com.nstrange.saasmonolith.dto.SubscriptionResponse;
import com.nstrange.saasmonolith.dto.SubscriptionUpdateRequest;
import com.nstrange.saasmonolith.entity.Subscription;
import com.nstrange.saasmonolith.entity.SubscriptionStatus;
import com.nstrange.saasmonolith.repository.SubscriptionRepo;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.PlanRepo;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import com.nstrange.saasmonolith.entity.BillingCycle;
import com.nstrange.saasmonolith.entity.Plan;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
public class SubscriptionService {

    private final SubscriptionRepo subscriptionRepo;
    private final CustomerRepo customerRepo;
    private final PlanRepo planRepo;

    public SubscriptionService(SubscriptionRepo subscriptionRepo, CustomerRepo customerRepo, PlanRepo planRepo) {
        this.subscriptionRepo = subscriptionRepo;
        this.customerRepo = customerRepo;
        this.planRepo = planRepo;
    }

    public SubscriptionResponse createSubscription(SubscriptionCreateRequest request) {
        Plan plan = planRepo.findById(request.getPlan_id())
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        Subscription subscription = new Subscription();
        subscription.setCustomer(customerRepo.getReferenceById(request.getTenant_id()));
        subscription.setPlan(plan);

        Instant startDate = Instant.now();
        subscription.setCurrentCycleStart(startDate);

        if (plan.getBillingCycle() == BillingCycle.MONTHLY) {
            subscription.setCurrentCycleEnd(startDate.plus(30, ChronoUnit.DAYS));
        } else if (plan.getBillingCycle() == BillingCycle.YEARLY) {
            subscription.setCurrentCycleEnd(startDate.plus(365, ChronoUnit.DAYS));
        }

        subscription.setStatus(SubscriptionStatus.ACTIVE);

        subscription = subscriptionRepo.save(subscription);
        return mapToResponse(subscription);
    }

    public List<SubscriptionResponse> getAllSubscriptions() {
        return subscriptionRepo.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SubscriptionResponse getSubscription(UUID id) {
        Subscription subscription = subscriptionRepo.findById(id)
                .orElse(null);
        if (subscription == null) return null;
        return mapToResponse(subscription);
    }

    public SubscriptionResponse updateSubscription(UUID id, SubscriptionUpdateRequest request) {
        Subscription subscription = subscriptionRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        if (request.getPlanId() != null) {
            Plan plan = planRepo.findById(request.getPlanId())
                    .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
            subscription.setPlan(plan);
        }

        if (request.getStatus() != null) {
            subscription.setStatus(request.getStatus());
        }

        subscription = subscriptionRepo.save(subscription);
        return mapToResponse(subscription);
    }

    public void deleteSubscription(UUID id) {
        subscriptionRepo.deleteById(id);
    }

    private SubscriptionResponse mapToResponse(Subscription subscription) {
        SubscriptionResponse response = new SubscriptionResponse();
        response.setId(subscription.getId());
        if (subscription.getCustomer() != null) {
            response.setCustomerId(subscription.getCustomer().getId());
        }
        if (subscription.getPlan() != null) {
            response.setPlanId(subscription.getPlan().getId());
        }
        response.setCurrentCycleStart(subscription.getCurrentCycleStart());
        response.setCurrentCycleEnd(subscription.getCurrentCycleEnd());
        response.setStatus(subscription.getStatus());
        return response;
    }
}