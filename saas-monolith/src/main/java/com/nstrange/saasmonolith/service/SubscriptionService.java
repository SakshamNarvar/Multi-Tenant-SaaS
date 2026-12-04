package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.InvoiceRequest;
import com.nstrange.saasmonolith.dto.SubscriptionDetailsDto;
import com.nstrange.saasmonolith.dto.SubscriptionResponse;
import com.nstrange.saasmonolith.dto.SubscriptionUpdateRequest;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.exception.ChargePilotException;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.PlanRepo;
import com.nstrange.saasmonolith.repository.SubscriptionRepo;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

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

    @Transactional
    public SubscriptionResponse initializeSubscriptionForTenant(String email, UUID planId) {
        UUID tenantId = requireTenantId(email);
        Customer platformCustomer = customerRepo.findCustomerByTenant_IdAndType(tenantId, CustomerType.PLATFORM_USER);
        if (platformCustomer == null) {
            throw new ChargePilotException(ErrorCode.CUSTOMER_NOT_FOUND_BY_TENANT);
        }
        Customer customer = lockCustomer(platformCustomer.getId(), tenantId, CustomerType.PLATFORM_USER);
        return createSubscription(customer, findAvailablePlan(planId, null));
    }

    @Transactional
    public SubscriptionResponse initializeSubscriptionForEndCustomerManually(String email, UUID customerId, UUID planId) {
        UUID tenantId = requireTenantId(email);
        Customer customer = lockCustomer(customerId, tenantId, CustomerType.END_USER);
        return createSubscription(customer, findAvailablePlan(planId, tenantId));
    }

    private UUID requireTenantId(String email) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(email);
        if (tenantId == null) {
            throw new ChargePilotException(ErrorCode.TENANT_NOT_FOUND_BY_ID);
        }
        return tenantId;
    }

    private Customer lockCustomer(UUID customerId, UUID tenantId, CustomerType type) {
        return customerRepo.findLockedByIdAndTenant_IdAndType(customerId, tenantId, type)
                .filter(customer -> Boolean.TRUE.equals(customer.getIsActive()))
                .orElseThrow(() -> new ChargePilotException(ErrorCode.CUSTOMER_NOT_FOUND_BY_ID));
    }

    private Plan findAvailablePlan(UUID planId, UUID tenantId) {
        Plan plan = planRepo.findById(planId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PLAN_NOT_FOUND_BY_ID));
        UUID planTenantId = plan.getTenant() == null ? null : plan.getTenant().getId();
        if (!Objects.equals(tenantId, planTenantId)) {
            throw new ChargePilotException(ErrorCode.PLAN_NOT_FOUND_BY_ID);
        }
        if (Boolean.TRUE.equals(plan.getIsArchived())) {
            throw new ChargePilotException(ErrorCode.PLAN_NOT_ACTIVE);
        }
        return plan;
    }

    private SubscriptionResponse createSubscription(Customer customer, Plan plan) {
        if (subscriptionRepo.existsByCustomer_IdAndPlan_IdAndStatusIn(customer.getId(), plan.getId(),
                List.of(SubscriptionStatus.DRAFT, SubscriptionStatus.TRIAL, SubscriptionStatus.ACTIVE))) {
            throw new ChargePilotException(ErrorCode.SUBSCRIPTION_ALREADY_EXISTS);
        }

        Instant startDate = Instant.now();
        long cycleDays = plan.getBillingCycle() == BillingCycle.YEARLY ? 365 : 30;
        Subscription subscription = new Subscription();
        subscription.setCustomer(customer);
        subscription.setPlan(plan);
        subscription.setCurrentCycleStart(startDate);
        subscription.setCurrentCycleEnd(startDate.plus(cycleDays, ChronoUnit.DAYS));
        subscription.setStatus(SubscriptionStatus.DRAFT);
        subscriptionRepo.save(subscription);

        InvoiceRequest invoiceRequest = new InvoiceRequest();
        invoiceRequest.setCustomer(customer.getId());
        invoiceRequest.setSubscription(subscription.getId());
        invoiceRequest.setAmountDue(plan.getPrice());
        invoiceRequest.setCurrency(customer.getTenant().getCurrency());
        invoiceRequest.setDueDate(startDate.plus(7, ChronoUnit.DAYS));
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

    public SubscriptionDetailsDto getSubscriptionDetails(String email, UUID id) {
        Subscription subscription = subscriptionRepo.findByIdAndCustomer_Tenant_Id(id, requireTenantId(email))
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

    public SubscriptionResponse cancelSubscription(UUID customerId) {
        Subscription subscription = subscriptionRepo.findByCustomer_IdAndStatusIn(customerId,
                List.of(SubscriptionStatus.DRAFT, SubscriptionStatus.TRIAL, SubscriptionStatus.ACTIVE));
        if (subscription != null) {
            subscription.setStatus(SubscriptionStatus.CANCELED);
            subscription = subscriptionRepo.save(subscription);
            log.info("Subscription with ID: {} canceled successfully.", subscription.getId());
            return mapToResponse(subscription);
        } else {
            throw new ChargePilotException(ErrorCode.SUBSCRIPTION_NOT_FOUND_BY_CUSTOMER);
        }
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
            response.setCustomerName(subscription.getCustomer().getName());
        }
        if (subscription.getPlan() != null) {
            response.setPlan(subscription.getPlan().getId());
            response.setPlanName(subscription.getPlan().getName());
        }
        response.setCurrentCycleStart(subscription.getCurrentCycleStart());
        response.setCurrentCycleEnd(subscription.getCurrentCycleEnd());
        response.setStatus(subscription.getStatus());
        return response;
    }
}
