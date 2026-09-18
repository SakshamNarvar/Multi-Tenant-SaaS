package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.exception.ChargePilotException;
import com.nstrange.saasmonolith.repository.SubscriptionRepo;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.PlanRepo;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Slf4j
@Service
public class SubscriptionService {

    private final SubscriptionRepo subscriptionRepo;
    private final CustomerRepo customerRepo;
    private final PlanRepo planRepo;
    private final InvoiceService invoiceService;
    private final TenantMemberRepo tenantMemberRepo;

    public SubscriptionService(
            SubscriptionRepo subscriptionRepo,
            CustomerRepo customerRepo,
            PlanRepo planRepo,
            InvoiceService invoiceService,
            TenantMemberRepo tenantMemberRepo) {
        this.subscriptionRepo = subscriptionRepo;
        this.customerRepo = customerRepo;
        this.planRepo = planRepo;
        this.invoiceService = invoiceService;
        this.tenantMemberRepo = tenantMemberRepo;
    }

    public SubscriptionResponse initializeSubscriptionForTenant(String tenantAdminEmail, UUID planId) {
        log.info("Checking if plan and customer exists.");

        Plan plan = planRepo.findById(planId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PLAN_NOT_FOUND_BY_ID));
        if (!plan.getIsArchived()) {
            throw new ChargePilotException(ErrorCode.PLAN_NOT_ACTIVE);
        }
        log.info("Valid plan exists.");

        Customer customer = customerRepo.findCustomerByTenant_IdAndType(
                tenantMemberRepo.extractTenantIdFromEmail(tenantAdminEmail),
                CustomerType.PLATFORM_USER
        );
        log.info("Valid customer exists.");

        log.info("Creating subscription with following details:");
        Subscription subscription = new Subscription();
        subscription.setCustomer(customer);
        log.info("Set customer as {}", customer.getName());
        subscription.setPlan(plan);
        log.info("Set plan with name: {}, and price: {}", plan.getName(), plan.getPrice());

        Instant startDate = Instant.now();
        subscription.setCurrentCycleStart(startDate);
        log.info("Set current cycle start as {}", startDate);

        if (plan.getBillingCycle() == BillingCycle.MONTHLY) {
            subscription.setCurrentCycleEnd(startDate.plus(30, ChronoUnit.DAYS));
        } else if (plan.getBillingCycle() == BillingCycle.YEARLY) {
            subscription.setCurrentCycleEnd(startDate.plus(365, ChronoUnit.DAYS));
        }
        log.info("Set current cycle end as {}", subscription.getCurrentCycleEnd());

        subscription.setStatus(SubscriptionStatus.DRAFT);
        log.info("Set subscription status as DRAFT");

        subscriptionRepo.save(subscription);
        log.info("Draft subscription created.");

        log.info("Creating invoice for the first billing cycle.");
        InvoiceRequest invoiceRequest = new InvoiceRequest();
        invoiceRequest.setCustomer(customer.getId());
        invoiceRequest.setSubscription(subscription.getId());
        invoiceRequest.setAmountDue(plan.getPrice());
        invoiceRequest.setCurrency(customer.getTenant().getCurrency());
        invoiceRequest.setDueDate(subscription.getCurrentCycleStart().plus(7, ChronoUnit.DAYS));

        invoiceService.createFirstInvoice(invoiceRequest);

        return mapToResponse(subscription);
    }

    public SubscriptionResponse initializeSubscriptionForEndCustomer(UUID tenantId, UUID customerId, UUID planId) {
        log.info("Checking if plan and customer exists.");
        Customer customer = customerRepo.findById(customerId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.CUSTOMER_NOT_FOUND_BY_ID));
        if (!customer.getTenant().getId().equals(tenantId)) {
            throw new ChargePilotException(ErrorCode.CUSTOMER_NOT_FOUND_BY_ID);
        }
        log.info("Valid customer exists.");

        Plan plan = planRepo.findById(planId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PLAN_NOT_FOUND_BY_ID));
        if (!plan.getIsArchived()) {
            throw new ChargePilotException(ErrorCode.PLAN_NOT_ACTIVE);
        }
        log.info("Valid plan exists.");

        log.info("Creating subscription with following details:");
        Subscription subscription = new Subscription();
        subscription.setCustomer(customer);
        log.info("Set customer as {}", customer.getName());
        subscription.setPlan(plan);
        log.info("Set plan with name: {}, and price: {}", plan.getName(), plan.getPrice());

        Instant startDate = Instant.now();
        subscription.setCurrentCycleStart(startDate);
        log.info("Set current cycle start as {}", startDate);

        if (plan.getBillingCycle() == BillingCycle.MONTHLY) {
            subscription.setCurrentCycleEnd(startDate.plus(30, ChronoUnit.DAYS));
        } else if (plan.getBillingCycle() == BillingCycle.YEARLY) {
            subscription.setCurrentCycleEnd(startDate.plus(365, ChronoUnit.DAYS));
        }
        log.info("Set current cycle end as {}", subscription.getCurrentCycleEnd());

        subscription.setStatus(SubscriptionStatus.DRAFT);
        log.info("Set subscription status as DRAFT");

        subscriptionRepo.save(subscription);
        log.info("Draft subscription created.");

        log.info("Creating invoice for the first billing cycle.");
        InvoiceRequest invoiceRequest = new InvoiceRequest();
        invoiceRequest.setCustomer(customer.getId());
        invoiceRequest.setSubscription(subscription.getId());
        invoiceRequest.setAmountDue(plan.getPrice());
        invoiceRequest.setCurrency(customer.getTenant().getCurrency());
        invoiceRequest.setDueDate(subscription.getCurrentCycleStart().plus(7, ChronoUnit.DAYS));

        invoiceService.createFirstInvoice(invoiceRequest);

        return mapToResponse(subscription);
    }

    public List<SubscriptionResponse> getAllSubscriptions() {
        log.info("Fetching all subscriptions.");
        return subscriptionRepo.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<SubscriptionResponse> getTenantSubscriptions(String tenantMemberEmail) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Fetching subscriptions for tenant with ID: {}", tenantId);
        return subscriptionRepo.findSubscriptionsByCustomer_Tenant_Id(tenantId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<SubscriptionResponse> getPlatformSubscriptions() {
        log.info("Fetching subscriptions for platform users.");
        return subscriptionRepo.findSubscriptionsByCustomer_Type(CustomerType.PLATFORM_USER).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SubscriptionResponse getSubscription(UUID id) {
        log.info("Fetching subscription with ID: {}", id);
        Subscription subscription = subscriptionRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.SUBSCRIPTION_NOT_FOUND_BY_ID));
        return mapToResponse(subscription);
    }

    public SubscriptionDetailsDto getSubscriptionDetails(UUID id) {
        Subscription subscription = subscriptionRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.SUBSCRIPTION_NOT_FOUND_BY_ID));
        SubscriptionDetailsDto detailsDto = new SubscriptionDetailsDto();
        detailsDto.setCustomerEmail(subscription.getCustomer().getEmail());
        detailsDto.setPlanName(subscription.getPlan().getName());
        detailsDto.setPlanPrice(subscription.getPlan().getPrice().toString());
        detailsDto.setPlanCurrency(subscription.getCustomer().getTenant().getCurrency());
        detailsDto.setBillingCycle(subscription.getPlan().getBillingCycle().name());
        detailsDto.setSubscriptionEndDate(subscription.getCurrentCycleEnd());
        detailsDto.setSubscriptionStatus(subscription.getStatus());
        return detailsDto;
    }

    public SubscriptionResponse updateSubscription(UUID id, SubscriptionUpdateRequest request) {
        Subscription subscription = subscriptionRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.SUBSCRIPTION_NOT_FOUND_BY_ID));

        if (request.getPlan() != null) {
            Plan plan = planRepo.findById(request.getPlan())
                    .orElseThrow(() -> new ChargePilotException(ErrorCode.PLAN_NOT_FOUND_BY_ID));
            subscription.setPlan(plan);
        }

        if (request.getStatus() != null) {
            subscription.setStatus(request.getStatus());
        }

        subscription = subscriptionRepo.save(subscription);
        log.info("Subscription with ID: {} updated successfully.", id);
        return mapToResponse(subscription);
    }

    public void deleteSubscription(UUID id) {
        log.info("Deleting subscription with ID: {}", id);
        subscriptionRepo.deleteById(id);
    }

    private SubscriptionResponse mapToResponse(Subscription subscription) {
        SubscriptionResponse response = new SubscriptionResponse();
        response.setId(subscription.getId());
        if (subscription.getCustomer() != null) {
            response.setCustomer(subscription.getCustomer().getId());
        }
        if (subscription.getPlan() != null) {
            response.setPlan(subscription.getPlan().getId());
        }
        response.setCurrentCycleStart(subscription.getCurrentCycleStart());
        response.setCurrentCycleEnd(subscription.getCurrentCycleEnd());
        response.setStatus(subscription.getStatus());
        return response;
    }
}