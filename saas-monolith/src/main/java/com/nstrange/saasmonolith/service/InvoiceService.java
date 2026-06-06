package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.InvoiceCreateRequest;
import com.nstrange.saasmonolith.dto.InvoiceResponse;
import com.nstrange.saasmonolith.dto.InvoiceUpdateRequest;
import com.nstrange.saasmonolith.entity.Customer;
import com.nstrange.saasmonolith.entity.Invoice;
import com.nstrange.saasmonolith.entity.InvoiceStatus;
import com.nstrange.saasmonolith.entity.Subscription;
import com.nstrange.saasmonolith.repository.CustomerRepo;
import com.nstrange.saasmonolith.repository.InvoiceRepo;
import com.nstrange.saasmonolith.repository.SubscriptionRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class InvoiceService {

    private final InvoiceRepo invoiceRepo;
    private final CustomerRepo customerRepo;
    private final SubscriptionRepo subscriptionRepo;

    public InvoiceService(InvoiceRepo invoiceRepo, CustomerRepo customerRepo, SubscriptionRepo subscriptionRepo) {
        this.invoiceRepo = invoiceRepo;
        this.customerRepo = customerRepo;
        this.subscriptionRepo = subscriptionRepo;
    }

    public InvoiceResponse createInvoice(InvoiceCreateRequest request) {
        Invoice invoice = new Invoice();

        if (request.getCustomerId() != null) {
            Customer customer = customerRepo.findById(request.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
            invoice.setCustomer(customer);
        }

        if (request.getSubscriptionId() != null) {
            Subscription subscription = subscriptionRepo.findById(request.getSubscriptionId())
                    .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
            invoice.setSubscription(subscription);
        }

        invoice.setAmountDue(request.getAmountDue());
        invoice.setAmountPaid(request.getAmountPaid());
        invoice.setCurrency(request.getCurrency());
        if (request.getStatus() != null) {
            invoice.setStatus(request.getStatus());
        } else {
            invoice.setStatus(InvoiceStatus.DRAFT);
        }
        invoice.setDueDate(request.getDueDate());
        invoice.setPaidAt(request.getPaidAt());
        invoice.setInvoicePdfUrl(request.getInvoicePdfUrl());

        Invoice savedInvoice = invoiceRepo.save(invoice);
        return mapToResponse(savedInvoice);
    }

    public List<InvoiceResponse> getAllInvoices() {
        return invoiceRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public InvoiceResponse getInvoice(UUID id) {
        return invoiceRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public InvoiceResponse updateInvoice(UUID id, InvoiceUpdateRequest request) {
        Invoice invoice = invoiceRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));

        if (request.getCustomerId() != null) {
            Customer customer = customerRepo.findById(request.getCustomerId())
                    .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
            invoice.setCustomer(customer);
        }

        if (request.getSubscriptionId() != null) {
            Subscription subscription = subscriptionRepo.findById(request.getSubscriptionId())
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
        return mapToResponse(savedInvoice);
    }

    public void deleteInvoice(UUID id) {
        invoiceRepo.deleteById(id);
    }

    private InvoiceResponse mapToResponse(Invoice invoice) {
        InvoiceResponse response = new InvoiceResponse();
        response.setId(invoice.getId());
        if (invoice.getCustomer() != null) {
            response.setCustomerId(invoice.getCustomer().getId());
        }
        if (invoice.getSubscription() != null) {
            response.setSubscriptionId(invoice.getSubscription().getId());
        }
        response.setAmountDue(invoice.getAmountDue());
        response.setAmountPaid(invoice.getAmountPaid());
        response.setCurrency(invoice.getCurrency());
        response.setStatus(invoice.getStatus());
        response.setDueDate(invoice.getDueDate());
        response.setPaidAt(invoice.getPaidAt());
        response.setInvoicePdfUrl(invoice.getInvoicePdfUrl());
        return response;
    }
}

