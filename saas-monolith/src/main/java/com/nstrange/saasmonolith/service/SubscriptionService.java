package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.SubscriptionCreateRequest;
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

    public void createSubscription(SubscriptionCreateRequest request) {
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

        subscriptionRepo.save(subscription);
    }
}