package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.CustomerRequest;
import com.nstrange.saasmonolith.dto.CustomerResponse;
import com.nstrange.saasmonolith.dto.CustomerUpdateRequest;
import com.nstrange.saasmonolith.service.CustomerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/customer/v1")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<CustomerResponse> createTenantCustomer(Authentication authentication, @RequestBody CustomerRequest request) {
        log.info("Received request to create customer for tenant: {}", authentication.getName());
        CustomerResponse response = customerService.createTenantCustomer(authentication.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<CustomerResponse>> getCustomersByTenant(Authentication authentication) {
        log.info("Received request to fetch customers for tenant: {}", authentication.getName());
        List<CustomerResponse> customers = customerService.getCustomersByTenant(authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(customers);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<CustomerResponse> getCustomerById(Authentication authentication, @PathVariable UUID id) {
        log.info("Received request to fetch customer with ID: {} for tenant: {}", id, authentication.getName());
        CustomerResponse response = customerService.getCustomerByTenantAndId(authentication.getName(), id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<CustomerResponse> updateTenantCustomer(Authentication authentication, @PathVariable UUID id, @RequestBody CustomerUpdateRequest request) {
        log.info("Received request to update customer with ID: {} for tenant: {}", id, authentication.getName());
        CustomerResponse response = customerService.updateTenantCustomer(authentication.getName(), id, request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<CustomerResponse> archiveTenantCustomer(Authentication authentication, @PathVariable UUID id) {
        log.info("Received request to archive customer with ID: {} for tenant: {}", id, authentication.getName());
        CustomerResponse response = customerService.archiveTenantCustomer(authentication.getName(), id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{id}/unarchive")
    @PreAuthorize("hasRole('TENANT_DEVELOPER')")
    public ResponseEntity<CustomerResponse> unarchiveTenantCustomer(Authentication authentication, @PathVariable UUID id) {
        log.info("Received request to unarchive customer with ID: {} for tenant: {}", id, authentication.getName());
        CustomerResponse response = customerService.unarchiveTenantCustomer(authentication.getName(), id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<CustomerResponse>> searchTenantCustomers(Authentication authentication, @RequestParam("query") String query) {
        log.info("Received request to search customers with query: {} for tenant: {}", query, authentication.getName());
        List<CustomerResponse> customers = customerService.searchTenantCustomers(authentication.getName(), query);
        return ResponseEntity.status(HttpStatus.OK).body(customers);
    }
}