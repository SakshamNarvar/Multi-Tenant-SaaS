package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.CustomerRequest;
import com.nstrange.saasmonolith.dto.CustomerResponse;
import com.nstrange.saasmonolith.dto.CustomerUpdateRequest;
import com.nstrange.saasmonolith.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

//    @PostMapping
//    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
//    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest request) {
//        CustomerResponse response = customerService.createCustomer(request);
//        return ResponseEntity.ok(response);
//    }

    @PostMapping("/tenant")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<CustomerResponse> createTenantCustomer(@RequestHeader("X-Tenant-ID") UUID tenantId, @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.createTenantCustomer(tenantId, request);
        return ResponseEntity.ok(response);
    }

    // only for testing purposes, in production this should be limited to admin users
    @GetMapping
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    //get all platform customers
    @GetMapping("/platform")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<List<CustomerResponse>> getPlatformCustomers() {
        return ResponseEntity.ok(customerService.getPlatformCustomers());
    }

    @GetMapping("/tenant")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<CustomerResponse>> getCustomersByTenant(@RequestParam UUID tenantId) {
        return ResponseEntity.ok(customerService.getCustomersByTenant(tenantId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CustomerResponse> getCustomer(@PathVariable UUID id) {
        CustomerResponse response = customerService.getCustomer(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tenant/{id}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<CustomerResponse> getCustomerByTenantAndId(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID id) {
        CustomerResponse response = customerService.getCustomerByTenantAndId(tenantId, id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<CustomerResponse> updateCustomer(@PathVariable UUID id, @RequestBody CustomerRequest request) {
        CustomerResponse response = customerService.updateCustomer(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/tenant/{id}")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<CustomerResponse> updateTenantCustomer(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID id, @RequestBody CustomerUpdateRequest request) {
        CustomerResponse response = customerService.updateTenantCustomer(tenantId, id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/tenant/{id}/archive")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<CustomerResponse> archiveTenantCustomer(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID id) {
        CustomerResponse response = customerService.archiveTenantCustomer(tenantId, id);
        return ResponseEntity.ok(response);
    }

    // avoid using this endpoint, instead
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
    public ResponseEntity<Void> deleteCustomer(@PathVariable UUID id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}

