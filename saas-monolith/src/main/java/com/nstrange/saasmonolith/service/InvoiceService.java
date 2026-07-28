package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.InvoiceRequest;
import com.nstrange.saasmonolith.dto.InvoiceResponse;
import com.nstrange.saasmonolith.dto.InvoiceUpdateRequest;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.mapper.InvoiceMapper;
import com.nstrange.saasmonolith.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class InvoiceService {

    private final InvoiceRepo invoiceRepo;
    private final CustomerRepo customerRepo;
    private final SubscriptionRepo subscriptionRepo;
    private final InvoiceMapper invoiceMapper;
    private final TenantRepo tenantRepo;
    private final TenantMemberRepo tenantMemberRepo;

    public InvoiceService(
            InvoiceRepo invoiceRepo,
            CustomerRepo customerRepo,
            SubscriptionRepo subscriptionRepo,
            InvoiceMapper invoiceMapper,
            TenantRepo tenantRepo,
            TenantMemberRepo tenantMemberRepo
    ) {
        this.invoiceRepo = invoiceRepo;
        this.customerRepo = customerRepo;
        this.subscriptionRepo = subscriptionRepo;
        this.invoiceMapper = invoiceMapper;
        this.tenantRepo = tenantRepo;
        this.tenantMemberRepo = tenantMemberRepo;
    }

//    public void createFirstInvoice(InvoiceRequest request) {
//
//        log.info("Checking if customer and subscription exists.");
//
//        if (request.getCustomer() != null && request.getSubscription() != null) {
//            Invoice invoice = new Invoice();
//            Customer customer = customerRepo.findById(request.getCustomer())
//                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
//            invoice.setCustomer(customer);
//            log.info("Valid customer exists.");
//            Subscription subscription = subscriptionRepo.findById(request.getSubscription())
//                    .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
//            invoice.setSubscription(subscription);
//            log.info("Valid subscription exists.");
//
//            invoice.setAmountDue(request.getAmountDue());
//            log.info("Set amount due as {}", request.getAmountDue());
//            invoice.setAmountPaid(null);
//            log.info("Set amount paid as 0");
//            invoice.setCurrency(request.getCurrency());
//            log.info("Set currency as {}", request.getCurrency());
//            invoice.setStatus(InvoiceStatus.OPEN);
//            log.info("Set status as OPEN");
//            invoice.setDueDate(request.getDueDate());
//            log.info("Set due date as {}", request.getDueDate());
//            invoice.setPaidAt(null);
//            log.info("Set paid at as null");
//            invoice.setInvoicePdfUrl(null);
//            log.info("Set invoice PDF URL as null");
//            invoice.setAttemptCount(0);
//            log.info("Set attempt count as 0");
//
//            Invoice savedInvoice = invoiceRepo.save(invoice);
//            log.info("Invoice created with ID: {}", savedInvoice.getId());
//            subscription.setStatus(SubscriptionStatus.TRIAL);
//            subscriptionRepo.save(subscription);
//            log.info("Subscription status updated to TRIAL for subscription ID: {}", subscription.getId());
//        } else {
//            throw new IllegalArgumentException("Customer and Subscription not provided");
//        }
//    }

    public void createFirstInvoice(InvoiceRequest request) {
        if (request.getCustomer() == null || request.getSubscription() == null) {
            throw new IllegalArgumentException("Customer and Subscription not provided");
        }
        log.info("Checking if customer and subscription exists.");
        Customer customer = customerRepo.findById(request.getCustomer())
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        Subscription subscription = subscriptionRepo.findById(request.getSubscription())
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        Invoice invoice = invoiceMapper.toEntity(customer, subscription, request);
//            invoice.setAmountPaid(null);
//            invoice.setStatus(InvoiceStatus.OPEN);
//            invoice.setPaidAt(null);
//            invoice.setInvoicePdfUrl(null);
        invoice.setAttemptCount(0);

        Invoice savedInvoice = invoiceRepo.save(invoice);
        log.info("Invoice created with ID: {}", savedInvoice.getId());
        subscription.setStatus(SubscriptionStatus.TRIAL);
        subscriptionRepo.save(subscription);
        log.info("Subscription status updated to TRIAL for subscription ID: {}", subscription.getId());
    }

    public List<InvoiceResponse> getAllInvoices() {
        log.info("Fetching all invoices.");
        return invoiceRepo.findAll().stream()
                .map(invoiceMapper::toResponse)
                .toList();
    }

    public List<InvoiceResponse> getAllTenantInvoices(String tenantMemberEmail) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Fetching all invoices for tenant ID: {}", tenantId);
        if (tenantRepo.existsById(tenantId)) {
            return invoiceRepo.findInvoicesByCustomer_Tenant_Id(tenantId).stream()
                    .map(invoiceMapper::toResponse)
                    .toList();
        } else {
            throw new IllegalArgumentException("Tenant not found");
        }
    }

    public List<InvoiceResponse> getInvoicesByCustomer(String tenantMemberEmail, UUID customerId) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Fetching invoices for customer ID: {} and tenant ID: {}", customerId, tenantId);
        if (tenantRepo.existsById(tenantId)) {
            if (customerRepo.existsById(customerId)) {
                log.info("Found customer with ID: {}", customerId);
                return invoiceRepo.findInvoicesByCustomer_Id(customerId).stream()
                        .map(invoiceMapper::toResponse)
                        .toList();
            } else {
                throw new IllegalArgumentException("Customer not found");
            }
        } else {
            throw new IllegalArgumentException("Tenant not found");
        }
    }

    public InvoiceResponse getInvoice(UUID id) {
        log.info("Fetching invoice with ID: {}", id);
        return invoiceMapper.toResponse(invoiceRepo.findInvoiceById(id));
    }

//    public InvoiceResponse updateInvoice(UUID id, InvoiceRequest request) {
//        log.info("Updating invoice with ID: {}", id);
//        Invoice invoice = invoiceRepo.findById(id)
//                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
//
//        if (request.getCustomer() != null) {
//            Customer customer = customerRepo.findById(request.getCustomer())
//                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
//            invoice.setCustomer(customer);
//        }
//        if (request.getSubscription() != null) {
//            Subscription subscription = subscriptionRepo.findById(request.getSubscription())
//                    .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
//            invoice.setSubscription(subscription);
//        }
//        if (request.getAmountDue() != null) {
//            invoice.setAmountDue(request.getAmountDue());
//        }
//        if (request.getAmountPaid() != null) {
//            invoice.setAmountPaid(request.getAmountPaid());
//        }
//        if (request.getCurrency() != null) {
//            invoice.setCurrency(request.getCurrency());
//        }
//        if (request.getStatus() != null) {
//            invoice.setStatus(request.getStatus());
//        }
//        if (request.getDueDate() != null) {
//            invoice.setDueDate(request.getDueDate());
//        }
//        if (request.getPaidAt() != null) {
//            invoice.setPaidAt(request.getPaidAt());
//        }
//        if (request.getInvoicePdfUrl() != null) {
//            invoice.setInvoicePdfUrl(request.getInvoicePdfUrl());
//        }
//        log.info("Saving updated invoice with ID: {}", id);
//        Invoice savedInvoice = invoiceRepo.save(invoice);
//        return invoiceMapper.toResponse(savedInvoice);
//    }

    public InvoiceResponse updateInvoice(UUID id, InvoiceUpdateRequest request) {
        Invoice invoice = invoiceRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
        log.info("Updating invoice with ID: {}", id);
        invoice = invoiceMapper.updateEntity(invoice, request);
        Invoice savedInvoice = invoiceRepo.save(invoice);
        log.info("Saved updated invoice with ID: {}", id);
        return invoiceMapper.toResponse(savedInvoice);
    }

    public void deleteInvoice(UUID id) {
        log.info("Deleting invoice with ID: {}", id);
        invoiceRepo.deleteById(id);
    }

    public InvoiceResponse updateInvoiceStatus(UUID id, InvoiceStatus status) {
        log.info("Updating invoice status with ID: {}", id);
        if (invoiceRepo.existsById(id)) {
            if (status != null) {
                Invoice invoice = invoiceRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
                invoice.setStatus(status);
                Invoice savedInvoice = invoiceRepo.save(invoice);
                log.info("Invoice status updated with ID: {}", id);
                return invoiceMapper.toResponse(savedInvoice);
            } else {
                throw new IllegalArgumentException("Status cannot be null");
            }
        } else {
            throw new IllegalArgumentException("Invoice not found");
        }
    }
}