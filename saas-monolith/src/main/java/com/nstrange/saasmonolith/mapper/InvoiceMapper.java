package com.nstrange.saasmonolith.mapper;

import com.nstrange.saasmonolith.dto.InvoiceRequest;
import com.nstrange.saasmonolith.dto.InvoiceResponse;
import com.nstrange.saasmonolith.dto.InvoiceUpdateRequest;
import com.nstrange.saasmonolith.entity.Customer;
import com.nstrange.saasmonolith.entity.Invoice;
import com.nstrange.saasmonolith.entity.Subscription;
import org.mapstruct.Mapper;

//import org.mapstruct.Mapper;
//import org.mapstruct.Mapping;
//import org.mapstruct.MappingConstants;
@Mapper(componentModel = "spring")
public class InvoiceMapper {

    public Invoice toEntity(Customer customer, Subscription subscription, InvoiceRequest request) {
        Invoice invoice = new Invoice();

        invoice.setCustomer(customer);
        invoice.setSubscription(subscription);
        invoice.setAmountDue(request.getAmountDue());
        invoice.setAmountPaid(request.getAmountPaid());
        invoice.setCurrency(request.getCurrency());
        invoice.setStatus(request.getStatus());
        invoice.setDueDate(request.getDueDate());
        invoice.setPaidAt(request.getPaidAt());
        invoice.setInvoicePdfUrl(request.getInvoicePdfUrl());

        return invoice;
    }

    public InvoiceResponse toResponse(Invoice invoice) {
        InvoiceResponse response = new InvoiceResponse();

        response.setId(invoice.getId());
        response.setCustomer(invoice.getCustomer().getId());
        response.setSubscription(invoice.getSubscription().getId());
        response.setAmountDue(invoice.getAmountDue());
        response.setAmountPaid(invoice.getAmountPaid());
        response.setCurrency(invoice.getCurrency());
        response.setStatus(invoice.getStatus());
        response.setDueDate(invoice.getDueDate());
        response.setPaidAt(invoice.getPaidAt());
        response.setInvoicePdfUrl(invoice.getInvoicePdfUrl());
        response.setAttemptCount(invoice.getAttemptCount());

        return response;
    }

    public Invoice updateEntity(Invoice invoice, InvoiceUpdateRequest request) {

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

        return invoice;
    }
}