package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.InvoiceRequest;
import com.nstrange.saasmonolith.dto.InvoiceResponse;
//import com.nstrange.saasmonolith.dto.InvoiceUpdateRequest;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.mapper.InvoiceMapper;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.InvoiceRepo;
import com.nstrange.saasmonolith.repository.SubscriptionRepo;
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

    public InvoiceService(InvoiceRepo invoiceRepo, CustomerRepo customerRepo, SubscriptionRepo subscriptionRepo, InvoiceMapper invoiceMapper) {
        this.invoiceRepo = invoiceRepo;
        this.customerRepo = customerRepo;
        this.subscriptionRepo = subscriptionRepo;
        this.invoiceMapper = invoiceMapper;
    }

    public InvoiceResponse createFirstInvoice(InvoiceRequest request) {
//        Invoice invoice = new Invoice();
        log.info("Checking if customer and subscription exists.");
//        if (request.getCustomer() != null) {
//            Customer customer = customerRepo.findById(request.getCustomer())
//                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
//            invoice.setCustomer(customer);
//        }
//        log.info("Valid customer exists.");
//        Subscription subscription = null;
//        if (request.getSubscription() != null) {
//            subscription = subscriptionRepo.findById(request.getSubscription())
//                    .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
//            invoice.setSubscription(subscription);
//        }
//        log.info("Valid subscription exists.");

        if (request.getCustomer() != null && request.getSubscription() != null) {
            Invoice invoice = new Invoice();
            Customer customer = customerRepo.findById(request.getCustomer())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
            invoice.setCustomer(customer);
            log.info("Valid customer exists.");
            Subscription subscription = subscriptionRepo.findById(request.getSubscription())
                    .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
            invoice.setSubscription(subscription);
            log.info("Valid subscription exists.");

            invoice.setAmountDue(request.getAmountDue());
            log.info("Set amount due as {}", request.getAmountDue());
            invoice.setAmountPaid(null);
            log.info("Set amount paid as 0");
            invoice.setCurrency(request.getCurrency());
            log.info("Set currency as {}", request.getCurrency());
            invoice.setStatus(InvoiceStatus.OPEN);
            log.info("Set status as OPEN");
            invoice.setDueDate(request.getDueDate());
            log.info("Set due date as {}", request.getDueDate());
            invoice.setPaidAt(null);
            log.info("Set paid at as null");
            invoice.setInvoicePdfUrl(null);
            log.info("Set invoice PDF URL as null");
            invoice.setAttemptCount(0);
            log.info("Set attempt count as 0");

            Invoice savedInvoice = invoiceRepo.save(invoice);
            log.info("Invoice created with ID: {}", savedInvoice.getId());
            subscription.setStatus(SubscriptionStatus.TRIAL);
            subscriptionRepo.save(subscription);
            log.info("Subscription status updated to TRIAL for subscription ID: {}", subscription.getId());

            return invoiceMapper.toResponse(savedInvoice);

        } else {
            throw new IllegalArgumentException("Customer and Subscription not provided");
        }

//        invoice.setAmountDue(request.getAmountDue());
//        log.info("Set amount due as {}", request.getAmountDue());
//        invoice.setAmountPaid(null);
//        log.info("Set amount paid as 0");
//        invoice.setCurrency(request.getCurrency());
//        log.info("Set currency as {}", request.getCurrency());
//        invoice.setStatus(InvoiceStatus.OPEN);
//        log.info("Set status as OPEN");
//        invoice.setDueDate(request.getDueDate());
//        log.info("Set due date as {}", request.getDueDate());
//        invoice.setPaidAt(null);
//        log.info("Set paid at as null");
//        invoice.setInvoicePdfUrl(null);
//        log.info("Set invoice PDF URL as null");
//        invoice.setAttemptCount(0);
//        log.info("Set attempt count as 0");
//
//        Invoice savedInvoice = invoiceRepo.save(invoice);
//        log.info("Invoice created with ID: {}", savedInvoice.getId());
//        subscription.setStatus(SubscriptionStatus.TRIAL);
//        subscriptionRepo.save(subscription);
//        log.info("Subscription status updated to TRIAL for subscription ID: {}", subscription.getId());

//        return invoiceMapper.toResponse(savedInvoice);
    }

    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepo.findAll().stream()
                .map(invoiceMapper::toResponse)
                .toList();
    }

    public InvoiceResponse getInvoice(UUID id) {
//        return invoiceRepo.findById(id)
//                .map(this::mapToResponse)
//                .orElse(null);
        return invoiceMapper.toResponse(invoiceRepo.findInvoiceById(id));
    }

    public InvoiceResponse updateInvoice(UUID id, InvoiceRequest request) {
        Invoice invoice = invoiceRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));

        if (request.getCustomer() != null) {
            Customer customer = customerRepo.findById(request.getCustomer())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
            invoice.setCustomer(customer);
        }

        if (request.getSubscription() != null) {
            Subscription subscription = subscriptionRepo.findById(request.getSubscription())
                    .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
            invoice.setSubscription(subscription);
        }

        if (request.getAmountDue() != null) {
            invoice.setAmountDue(request.getAmountDue());
        }

        if (request.getAmountPaid() != null) {
            invoice.setAmountPaid(request.getAmountPaid());
        }

        if (request.getCurrency() != null) {
            invoice.setCurrency(request.getCurrency());
        }

        if (request.getStatus() != null) {
            invoice.setStatus(request.getStatus());
        }

        if (request.getDueDate() != null) {
            invoice.setDueDate(request.getDueDate());
        }

        if (request.getPaidAt() != null) {
            invoice.setPaidAt(request.getPaidAt());
        }

        if (request.getInvoicePdfUrl() != null) {
            invoice.setInvoicePdfUrl(request.getInvoicePdfUrl());
        }

        Invoice savedInvoice = invoiceRepo.save(invoice);
        return invoiceMapper.toResponse(savedInvoice);
    }

    public void deleteInvoice(UUID id) {
        invoiceRepo.deleteById(id);
    }

    public InvoiceResponse updateInvoiceStatus(UUID id, InvoiceStatus status) {
        if (invoiceRepo.existsById(id)) {
            if (status != null) {
                Invoice invoice = invoiceRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
                invoice.setStatus(status);
                Invoice savedInvoice = invoiceRepo.save(invoice);
                return invoiceMapper.toResponse(savedInvoice);
            } else {
                throw new IllegalArgumentException("Status cannot be null");
            }
        } else {
            throw new IllegalArgumentException("Invoice not found");
        }
    }

//    private InvoiceResponse mapToResponse(Invoice invoice) {
//        InvoiceResponse response = new InvoiceResponse();
//        response.setId(invoice.getId());
//        if (invoice.getCustomer() != null) {
//            response.setCustomer(invoice.getCustomer().getId());
//        }
//        if (invoice.getSubscription() != null) {
//            response.setSubscription(invoice.getSubscription().getId());
//        }
//        response.setAmountDue(invoice.getAmountDue());
//        response.setAmountPaid(invoice.getAmountPaid());
//        response.setCurrency(invoice.getCurrency());
//        response.setStatus(invoice.getStatus());
//        response.setDueDate(invoice.getDueDate());
//        response.setPaidAt(invoice.getPaidAt());
//        response.setInvoicePdfUrl(invoice.getInvoicePdfUrl());
//        return response;
//    }
}

