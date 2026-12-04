package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.*;
import com.nstrange.saasmonolith.entity.InvoiceStatus;
import com.nstrange.saasmonolith.entity.TenantStatus;
import com.nstrange.saasmonolith.service.*;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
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

    @PostMapping("/create-platform-admin")
    public ResponseEntity<AuthUserResponse> createPlatformAdminAuthUser(@RequestParam("email") String email, @RequestHeader("X-Secure-Key") String secureKey) {
        log.info("Received request to create platform admin user with email: {}", email);
        AuthUserResponse response = authUserService.createPlatformAdminAuthUser(email, secureKey);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/auth-users")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AuthUserResponse> createAuthUser(@RequestBody AuthUserRequest request) {
        log.info("SYSTEM ADMIN - Received request to create auth user: {}", request);
        AuthUserResponse response = authUserService.createAuthUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/auth-users/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<AuthUserResponse>> getAllAuthUsers() {
        log.info("SYSTEM ADMIN - Fetching all auth users");
        return ResponseEntity.status(HttpStatus.OK).body(authUserService.getAllAuthUsers());
    }

    @GetMapping("/auth-users/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AuthUserResponse> getAuthUser(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Fetching auth user with ID: {}", id);
        AuthUserResponse response = authUserService.getAuthUser(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/auth-users/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<AuthUserResponse> updateAuthUser(@PathVariable UUID id, @RequestBody AuthUserRequest request) {
        log.info("SYSTEM ADMIN - Received request to update auth user with ID: {}", id);
        AuthUserResponse response = authUserService.updateAuthUser(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/auth-users/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteAuthUser(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to delete auth user with ID: {}", id);
        authUserService.deleteAuthUser(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // TENANT MEMBER

    @GetMapping("/tenant-member/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<TenantMemberResponse>> getAllTenantMembers() {
        log.info("SYSTEM ADMIN - Fetching all tenant members");
        return ResponseEntity.status(HttpStatus.OK).body(tenantMemberService.getAll());
    }

    @GetMapping("/tenant-member/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<TenantMemberResponse> getTenantMember(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Fetching tenant member with ID: {}", id);
        TenantMemberResponse response = tenantMemberService.getTenantMember(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/tenant-member/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTenantMember(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to delete tenant member with ID: {}", id);
        tenantMemberService.deleteTenantMember(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/tenant-member/tenant/{tenantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTenantMembersByTenant(@PathVariable UUID tenantId) {
        log.info("SYSTEM ADMIN - Received request to delete tenant members for tenant with ID: {}", tenantId);
        tenantMemberService.deleteAllTenantMembersForTenant(tenantId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // PLAN

    @PostMapping("/plans/platform") // 1
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> createPlatformPlan(@RequestBody PlanRequest request) {
        log.info("SYSTEM ADMIN - Received request to create platform plan: {}", request);
        PlanResponse response = planService.createPlatformPlan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/plans/all") // 3
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<PlanResponse>> getAllPlans() {
        log.info("SYSTEM ADMIN - Received request to get all plans");
        List<PlanResponse> plans = planService.getAllPlans();
        return ResponseEntity.status(HttpStatus.OK).body(plans);
    }

    @GetMapping("/plans/platform") // 4
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<PlanResponse>> getPlatformPlansAll() {
        log.info("SYSTEM ADMIN - Received request to get all platform plans");
        List<PlanResponse> plans = planService.getPlatformPlansAll();
        return ResponseEntity.status(HttpStatus.OK).body(plans);
    }

    @GetMapping("/plans/{planId}") // 7
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> getAnyPlan(@PathVariable UUID planId) {
        log.info("SYSTEM ADMIN - Received request to get plan with ID: {}", planId);
        PlanResponse response = planService.getAnyPlan(planId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/plans/{planId}") // 9
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> updateAnyPlan(@PathVariable UUID planId, @RequestBody PlanRequest request) {
        log.info("SYSTEM ADMIN - Received request to update plan with ID: {}", planId);
        PlanResponse response = planService.updateAnyPlan(planId, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/plans/{planId}/hard-delete") // 11
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> hardDeletePlan(@PathVariable UUID planId) {
        log.info("SYSTEM ADMIN - Received request to hard delete plan with ID: {}", planId);
        planService.hardDeletePlan(planId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/plans/{planId}/archive") // 12
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> archivePlan(@PathVariable UUID planId) {
        log.info("SYSTEM ADMIN - Received request to archive plan with ID: {}", planId);
        PlanResponse response = planService.archivePlan(planId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/plans/{planId}/unarchive") // 13
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PlanResponse> unarchivePlan(@PathVariable UUID planId) {
        log.info("SYSTEM ADMIN - Received request to unarchive plan with ID: {}", planId);
        PlanResponse response = planService.unarchivePlan(planId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // CUSTOMER

    @GetMapping("/customer/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        log.info("SYSTEM ADMIN - Received request to get all customers");
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getAllCustomers());
    }

    @GetMapping("/customer/platform")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<CustomerResponse>> getPlatformCustomers() {
        log.info("SYSTEM ADMIN - Received request to get platform customers");
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getPlatformCustomers());
    }

    @GetMapping("/customer/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to get customer with ID: {}", id);
        CustomerResponse response = customerService.getCustomer(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/customer/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable UUID id, @RequestBody CustomerRequest request) {
        log.info("SYSTEM ADMIN - Received request to update customer with ID: {}", id);
        CustomerResponse response = customerService.updateCustomer(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/customer/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to delete customer with ID: {}", id);
        customerService.deleteCustomer(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // INVOICE

    @GetMapping("/invoice/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<InvoiceResponse>> getAllInvoices() {
        log.info("SYSTEM ADMIN - Received request to get all invoices");
        return ResponseEntity.status(HttpStatus.OK).body(invoiceService.getAllInvoices());
    }

    @GetMapping("/invoice/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to get invoice with ID: {}", id);
        InvoiceResponse response = invoiceService.getInvoice(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/invoice/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<InvoiceResponse> updateInvoice(@PathVariable UUID id, @RequestBody InvoiceUpdateRequest request) {
        log.info("SYSTEM ADMIN - Received request to update invoice with ID: {}", id);
        InvoiceResponse response = invoiceService.updateInvoice(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/invoice/{id}/status")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<InvoiceResponse> updateInvoiceStatus(@PathVariable UUID id, @RequestParam @Valid InvoiceStatus status) {
        log.info("SYSTEM ADMIN - Received request to update invoice status with ID: {}", id);
        InvoiceResponse response = invoiceService.updateInvoiceStatus(id, status);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/invoice/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteInvoice(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to delete invoice with ID: {}", id);
        invoiceService.deleteInvoice(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // PAYMENT

    @PatchMapping("/payment/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<PaymentResponse> updatePayment(@PathVariable UUID id, @RequestBody PaymentUpdateRequest request) {
        log.info("SYSTEM ADMIN - Received request to update payment with ID: {}", id);
        PaymentResponse response = paymentService.updatePayment(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/payment/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deletePayment(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to delete payment with ID: {}", id);
        paymentService.deletePayment(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    // TENANT

    @GetMapping("/tenant/{tenantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<TenantResponse> getTenantDetails(@PathVariable UUID tenantId) {
        log.info("SYSTEM ADMIN - Received request to get details for tenant ID: {}", tenantId);
        TenantResponse response = tenantService.getTenantDetailsSys(tenantId);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/tenant/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<TenantResponse>> getAllTenants() {
        log.info("SYSTEM ADMIN - Received request to get all tenants");
        return ResponseEntity.status(HttpStatus.OK).body(tenantService.getAllTenants());
    }

    @PatchMapping("/tenant/{tenantId}/status")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<String> updateTenantStatus(@PathVariable UUID tenantId, @RequestBody @Valid TenantStatus status) {
        log.info("SYSTEM ADMIN - Received request to update status for tenant ID: {} to {}", tenantId, status);
        String msg = tenantService.updateTenantStatus(tenantId, status);
        return ResponseEntity.status(HttpStatus.OK).body(msg);
    }

    @DeleteMapping("/tenant/{tenantId}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteTenant(@PathVariable UUID tenantId) {
        log.info("SYSTEM ADMIN - Received request to delete tenant ID: {}", tenantId);
        tenantService.deleteTenant(tenantId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/tenant/search")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<TenantResponse>> searchTenants(@RequestParam("query") String query) {
        log.info("SYSTEM ADMIN - Received request to search tenants with query: {}", query);
        return ResponseEntity.status(HttpStatus.OK).body(tenantService.searchTenants(query));
    }

    // SUBSCRIPTION

    @GetMapping("/subscription/all")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<SubscriptionResponse>> getAllSubscriptions() {
        log.info("SYSTEM ADMIN - Received request to get all subscriptions");
        return ResponseEntity.status(HttpStatus.OK).body(subscriptionService.getAllSubscriptions());
    }

    @GetMapping("/subscription/get-platform")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<SubscriptionResponse>> getPlatformSubscriptions() {
        log.info("SYSTEM ADMIN - Received request to get platform subscriptions");
        return ResponseEntity.status(HttpStatus.OK).body(subscriptionService.getPlatformSubscriptions());
    }

    @GetMapping("/subscription/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to get subscription with ID: {}", id);
        SubscriptionResponse response = subscriptionService.getSubscription(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/subscription/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<SubscriptionResponse> updateSubscription(@PathVariable UUID id, @RequestBody SubscriptionUpdateRequest request) {
        log.info("SYSTEM ADMIN - Received request to update subscription with ID: {}", id);
        SubscriptionResponse response = subscriptionService.updateSubscription(id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/subscription/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteSubscription(@PathVariable UUID id) {
        log.info("SYSTEM ADMIN - Received request to delete subscription with ID: {}", id);
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}