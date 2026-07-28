package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.entity.InvoiceStatus;
import com.nstrange.saasmonolith.entity.TenantStatus;
import com.nstrange.saasmonolith.service.*;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/system-admin")
public class SystemAdminController {

    private final AuthUserService authUserService;
    private final TenantMemberService tenantMemberService;
    private final PlanService planService;
    private final CustomerService customerService;
    private final InvoiceService invoiceService;
    private final PaymentService paymentService;
    private final TenantService tenantService;
    private final SubscriptionService subscriptionService;

    public SystemAdminController(
            AuthUserService authUserService,
            TenantMemberService tenantMemberService,
            PlanService planService,
            CustomerService customerService,
            InvoiceService invoiceService,
            PaymentService paymentService,
            TenantService tenantService,
            SubscriptionService subscriptionService
    ) {
        this.authUserService = authUserService;
        this.tenantMemberService = tenantMemberService;
        this.planService = planService;
        this.customerService = customerService;
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
        this.tenantService = tenantService;
        this.subscriptionService = subscriptionService;
    }

    // AUTH USER

    @PostMapping("/auth-users")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AuthUserResponse> createAuthUser(@RequestBody AuthUserRequest request) {
        AuthUserResponse response = authUserService.createAuthUser(request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/auth-users/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<AuthUserResponse>> getAllAuthUsers() {
        return ResponseEntity.ok(authUserService.getAllAuthUsers());
    }
    @GetMapping("/auth-users/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AuthUserResponse> getAuthUser(@PathVariable UUID id) {
        AuthUserResponse response = authUserService.getAuthUser(id);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/auth-users/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AuthUserResponse> updateAuthUser(@PathVariable UUID id, @RequestBody AuthUserRequest request) {
        AuthUserResponse response = authUserService.updateAuthUser(id, request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/auth-users/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteAuthUser(@PathVariable UUID id) {
        authUserService.deleteAuthUser(id);
        return ResponseEntity.noContent().build();
    }

    // TENANT MEMBER

    @GetMapping("/tenant-member/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<TenantMemberResponse>> getAllTenantMembers() {
        return ResponseEntity.ok(tenantMemberService.getAll());
    }
    @GetMapping("/tenant-member/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<TenantMemberResponse> getTenantMember(@PathVariable UUID id) {
        TenantMemberResponse response = tenantMemberService.getTenantMember(id);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/tenant-member/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTenantMember(@PathVariable UUID id) {
        tenantMemberService.deleteTenantMember(id);
        return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/tenant-member/tenant/{tenantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTenantMembersByTenant(@PathVariable UUID tenantId) {
        tenantMemberService.deleteAllTenantMembersForTenant(tenantId);
        return ResponseEntity.noContent().build();
    }

    // PLAN

    @PostMapping("/plans/platform") // 1
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> createPlatformPlan(@RequestBody PlanRequest request) {
        log.info("Received request to create platform plan: {}", request);
        PlanResponse response = planService.createPlatformPlan(request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/plans/all") // 3
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<PlanResponse>> getAllPlans() {
        log.info("Received request to get all plans");
        List<PlanResponse> plans = planService.getAllPlans();
        return ResponseEntity.ok(plans);
    }
    @GetMapping("/plans/platform") // 4
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<PlanResponse>> getPlatformPlansAll() {
        log.info("Received request to get all platform plans");
        List<PlanResponse> plans = planService.getPlatformPlansAll();
        return ResponseEntity.ok(plans);
    }
    @GetMapping("/plans/{planId}") // 7
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> getAnyPlan(@PathVariable UUID planId) {
        log.info("Received request to get plan with ID: {}", planId);
        PlanResponse response = planService.getAnyPlan(planId);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/plans/{planId}") // 9
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> updateAnyPlan(@PathVariable UUID planId, @RequestBody PlanRequest request) {
        log.info("Received request to update plan with ID: {}", planId);
        PlanResponse response = planService.updateAnyPlan(planId, request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/plans/{planId}/hard-delete") // 11
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> hardDeletePlan(@PathVariable UUID planId) {
        log.info("Received request to hard delete plan with ID: {}", planId);
        planService.hardDeletePlan(planId);
        return ResponseEntity.noContent().build();
    }
    @DeleteMapping("/plans/{planId}/archive") // 12
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> archivePlan(@PathVariable UUID planId) {
        log.info("Received request to archive plan with ID: {}", planId);
        PlanResponse response = planService.archivePlan(planId);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/plans/{planId}/unarchive") // 13
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> unarchivePlan(@PathVariable UUID planId) {
        log.info("Received request to unarchive plan with ID: {}", planId);
        PlanResponse response = planService.unarchivePlan(planId);
        return ResponseEntity.ok(response);
    }

    // CUSTOMER

    @GetMapping("/customer/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }
    @GetMapping("/customer/platform")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<CustomerResponse>> getPlatformCustomers() {
        return ResponseEntity.ok(customerService.getPlatformCustomers());
    }
    @GetMapping("/customer/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable UUID id) {
        CustomerResponse response = customerService.getCustomer(id);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/customer/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable UUID id, @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/customer/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }

    // INVOICE

    @GetMapping("/invoice/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices() {
        return ResponseEntity.ok(invoiceService.getAllInvoices());
    }
    @GetMapping("/invoice/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable UUID id) {
        InvoiceResponse response = invoiceService.getInvoice(id);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/invoice/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<InvoiceResponse> updateInvoice(@PathVariable UUID id, @RequestBody InvoiceUpdateRequest request) {
        InvoiceResponse response = invoiceService.updateInvoice(id, request);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/invoice/{id}/status")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<InvoiceResponse> updateInvoiceStatus(@PathVariable UUID id, @RequestParam InvoiceStatus status) {
        InvoiceResponse response = invoiceService.updateInvoiceStatus(id, status);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/invoice/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteInvoice(@PathVariable UUID id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }

    // PAYMENT

    @PatchMapping("/payment/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PaymentResponse> updatePayment(@PathVariable UUID id, @RequestBody PaymentUpdateRequest request) {
        PaymentResponse response = paymentService.updatePayment(id, request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/payment/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deletePayment(@PathVariable UUID id) {
        paymentService.deletePayment(id);
        return ResponseEntity.noContent().build();
    }

    // TENANT

    @GetMapping("/tenant/{tenantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<TenantResponse> getTenantDetails(@PathVariable UUID tenantId) {
        log.info("Received request to get details for tenant ID: {}", tenantId);
        TenantResponse response = tenantService.getTenantDetailsSys(tenantId);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/tenant/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<TenantResponse>> getAllTenants() {
        log.info("Received request to get all tenants");
        return ResponseEntity.ok(tenantService.getAllTenants());
    }
    @PatchMapping("/tenant/{tenantId}/status")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<String> updateTenantStatus(@PathVariable UUID tenantId, @RequestBody @Valid TenantStatus status) {
        log.info("Received request to update status for tenant ID: {} to {}", tenantId, status);
        String msg = tenantService.updateTenantStatus(tenantId, status);
        return ResponseEntity.ok(msg);
    }
    @DeleteMapping("/tenant/{tenantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTenant(@PathVariable UUID tenantId) {
        log.info("Received request to delete tenant ID: {}", tenantId);
        tenantService.deleteTenant(tenantId);
        return ResponseEntity.noContent().build();
    }

    // SUBSCRIPTION

    @GetMapping("/subscription/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<SubscriptionResponse>> getAllSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getAllSubscriptions());
    }
    @GetMapping("/subscription/get-platform")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<SubscriptionResponse>> getPlatformSubscriptions() {
        return ResponseEntity.ok(subscriptionService.getPlatformSubscriptions());
    }
    @GetMapping("/subscription/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable UUID id) {
        SubscriptionResponse response = subscriptionService.getSubscription(id);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/subscription/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SubscriptionResponse> updateSubscription(@PathVariable UUID id, @RequestBody SubscriptionUpdateRequest request) {
        SubscriptionResponse response = subscriptionService.updateSubscription(id, request);
        return ResponseEntity.ok(response);
    }
    @DeleteMapping("/subscription/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteSubscription(@PathVariable UUID id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
}