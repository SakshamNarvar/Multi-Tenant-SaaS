package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.dto.InvoiceRequest;
import com.nstrange.saasmonolith.dto.InvoiceResponse;
import com.nstrange.saasmonolith.entity.InvoiceStatus;
import com.nstrange.saasmonolith.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/invoice/v1")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    // not sure if this is needed, but for now, let's keep it for dev purposes
//    @GetMapping("/dev")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<List<InvoiceResponse>> getAllInvoices() {
//        return ResponseEntity.ok(invoiceService.getAllInvoices());
//    }

//    @GetMapping("/all")
//    @PreAuthorize("hasRole('TENANT_VIEWER')")
//    public ResponseEntity<List<InvoiceResponse>> getAllTenantInvoices(@RequestHeader("X-Tenant-ID") UUID tenantId) {
//        return ResponseEntity.ok(invoiceService.getAllTenantInvoices(tenantId));
//    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<InvoiceResponse>> getAllTenantInvoices(Authentication authentication) {
        return ResponseEntity.status(200).body(invoiceService.getAllTenantInvoices(authentication.getName()));
    }

//    @GetMapping("/customer/{customerId}")
//    @PreAuthorize("hasRole('TENANT_VIEWER')")
//    public ResponseEntity<List<InvoiceResponse>> getInvoicesByCustomer(@RequestHeader("X-Tenant-ID") UUID tenantId, @PathVariable UUID customerId) {
//        return ResponseEntity.ok(invoiceService.getInvoicesByCustomer(tenantId, customerId));
//    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('TENANT_VIEWER')")
    public ResponseEntity<List<InvoiceResponse>> getInvoicesByCustomer(Authentication authentication, @PathVariable UUID customerId) {
        return ResponseEntity.status(200).body(invoiceService.getInvoicesByCustomer(authentication.getName(), customerId));
    }

//    @GetMapping("/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<InvoiceResponse> getInvoice(@PathVariable UUID id) {
//        InvoiceResponse response = invoiceService.getInvoice(id);
//        if (response == null) {
//            return ResponseEntity.notFound().build();
//        }
//        return ResponseEntity.ok(response);
//    }
//
//    @PatchMapping("/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<InvoiceResponse> updateInvoice(@PathVariable UUID id, @RequestBody InvoiceRequest request) {
//        InvoiceResponse response = invoiceService.updateInvoice(id, request);
//        return ResponseEntity.ok(response);
//    }
//
//    @PatchMapping("/{id}/status")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<InvoiceResponse> updateInvoiceStatus(@PathVariable UUID id, @RequestParam InvoiceStatus status) {
//        InvoiceResponse response = invoiceService.updateInvoiceStatus(id, status);
//        return ResponseEntity.ok(response);
//    }
//
//    @DeleteMapping("/{id}")
//    @PreAuthorize("hasRole('SYSTEM_ADMIN')")
//    public ResponseEntity<Void> deleteInvoice(@PathVariable UUID id) {
//        invoiceService.deleteInvoice(id);
//        return ResponseEntity.noContent().build();
//    }
}

