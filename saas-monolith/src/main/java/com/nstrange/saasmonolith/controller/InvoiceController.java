package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.InvoiceResponse;
import com.nstrange.saasmonolith.service.InvoiceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/invoice/v1")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<InvoiceResponse>> getAllTenantInvoices(Authentication authentication) {
        log.info("Fetching all invoices for tenant: {}", authentication.getName());
        List<InvoiceResponse> invoices = invoiceService.getAllTenantInvoices(authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(invoices);
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByCustomer(Authentication authentication, @PathVariable UUID customerId) {
        log.info("Fetching invoices for customer: {}", customerId);
        List<InvoiceResponse> invoices = invoiceService.getInvoicesByCustomer(authentication.getName(), customerId);
        return ResponseEntity.status(HttpStatus.OK).body(invoices);
    }
}