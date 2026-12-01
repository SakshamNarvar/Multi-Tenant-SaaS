package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.InvoiceRequest;
import com.nstrange.saasmonolith.dto.InvoiceResponse;
import com.nstrange.saasmonolith.dto.InvoiceUpdateRequest;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.exception.ChargePilotException;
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

    public void createFirstInvoice(InvoiceRequest request) {
        if (request.getCustomer() == null || request.getCustomer().toString().isBlank()) {
            throw new ChargePilotException(ErrorCode.INVOICE_CUSTOMER_REQUIRED);
        }
        if (request.getSubscription() == null || request.getSubscription().toString().isBlank()) {
            throw new ChargePilotException(ErrorCode.INVOICE_SUBSCRIPTION_REQUIRED);
        }
        log.info("Checking if customer and subscription exists.");
        Customer customer = customerRepo.findById(request.getCustomer())
                .orElseThrow(() -> new ChargePilotException(ErrorCode.CUSTOMER_NOT_FOUND_BY_ID));
        Subscription subscription = subscriptionRepo.findById(request.getSubscription())
                .orElseThrow(() -> new ChargePilotException(ErrorCode.SUBSCRIPTION_NOT_FOUND_BY_ID));

        Invoice invoice = invoiceMapper.toEntity(customer, subscription, request);

        invoice.setAttemptCount(0);
        invoice.setStatus(InvoiceStatus.DRAFT);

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
            throw new ChargePilotException(ErrorCode.TENANT_NOT_FOUND_BY_ID);
        }
    }

    public List<InvoiceResponse> getInvoicesByCustomer(String tenantMemberEmail, UUID customerId) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(tenantMemberEmail);
        log.info("Fetching invoices for customer ID: {} and tenant ID: {}", customerId, tenantId);
        if (tenantRepo.existsById(tenantId)) {
            if (customerRepo.findCustomerByTenant_IdAndId(tenantId, customerId) != null) {
                log.info("Found customer with ID: {}", customerId);
                return invoiceRepo.findInvoicesByCustomer_Id(customerId).stream()
                        .map(invoiceMapper::toResponse)
                        .toList();
            } else {
                throw new ChargePilotException(ErrorCode.CUSTOMER_NOT_FOUND_BY_ID);
            }
        } else {
            throw new ChargePilotException(ErrorCode.TENANT_NOT_FOUND_BY_ID);
        }
    }

    public InvoiceResponse getInvoice(UUID id) {
        log.info("Fetching invoice with ID: {}", id);
        return invoiceMapper.toResponse(invoiceRepo.findInvoiceById(id));
    }

    public InvoiceResponse updateInvoice(UUID id, InvoiceUpdateRequest request) {
        Invoice invoice = invoiceRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.INVOICE_NOT_FOUND_BY_ID));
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
                Invoice invoice = invoiceRepo.findById(id)
                        .orElseThrow(() -> new ChargePilotException(ErrorCode.INVOICE_NOT_FOUND_BY_ID));
                invoice.setStatus(status);
                Invoice savedInvoice = invoiceRepo.save(invoice);
                log.info("Invoice status updated with ID: {}", id);
                return invoiceMapper.toResponse(savedInvoice);
            } else {
                throw new ChargePilotException(ErrorCode.INVOICE_STATUS_REQUIRED);
            }
        } else {
            throw new ChargePilotException(ErrorCode.INVOICE_NOT_FOUND_BY_ID);
        }
    }
}
