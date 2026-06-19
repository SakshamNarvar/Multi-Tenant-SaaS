package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.PaymentCreateRequest;
import com.nstrange.saasmonolith.dto.PaymentResponse;
import com.nstrange.saasmonolith.dto.PaymentUpdateRequest;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.repository.InvoiceRepo;
import com.nstrange.saasmonolith.repository.PaymentRepo;
import com.nstrange.saasmonolith.repository.SubscriptionRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PaymentService {

    private final PaymentRepo paymentRepo;
    private final InvoiceRepo invoiceRepo;
    private final SubscriptionRepo subscriptionRepo;

    public PaymentService(PaymentRepo paymentRepo, InvoiceRepo invoiceRepo, SubscriptionRepo subscriptionRepo) {
        this.paymentRepo = paymentRepo;
        this.invoiceRepo = invoiceRepo;
        this.subscriptionRepo = subscriptionRepo;
    }

    public PaymentResponse createPayment(PaymentCreateRequest request) {
        log.info("Checking if valid invoice exists.");
        if (invoiceRepo.existsById(request.getInvoice())) {
            Invoice invoice = invoiceRepo.findInvoiceById(request.getInvoice());
            if (invoice.getStatus().equals(InvoiceStatus.OPEN)) {
                if (invoice.getAttemptCount() < 5) {
                    log.info("Invoice found valid. Creating payment request.");
                    Payment payment = new Payment();
                    payment.setInvoice(invoice);
                    payment.setAmount(invoice.getAmountDue());
                    payment.setCurrency(invoice.getCurrency());
                    payment.setPaymentMethod(request.getPaymentMethod());
                    payment.setExternalTransactionId(request.getExternalTransactionId());
                    Instant processedTime = Instant.now();
                    payment.setProcessedAt(processedTime);
                    payment.setStatus(PaymentStatus.PENDING);

                    Payment savedPayment = paymentRepo.save(payment);
                    log.info("Payment created with id: {}", savedPayment.getId());
                    invoice.setAttemptCount(invoice.getAttemptCount() + 1);
                    invoiceRepo.save(invoice);
                    return mapToResponse(savedPayment);
                } else {
                    invoice.setStatus(InvoiceStatus.VOID);
                    invoiceRepo.save(invoice);
                    log.error("Invoice with id {} has exceeded maximum payment attempts and is now marked as VOID", invoice.getId());
                    throw new IllegalArgumentException("Invoice has exceeded maximum payment attempts");
                }
            } else {
                log.error("Invoice with id {} is not in OPEN status, cannot process payment", invoice.getId());
                throw new IllegalArgumentException("Invoice is not in OPEN status, cannot process payment");
            }
        } else {
            log.error("Invoice with id {} not found", request.getInvoice());
            throw new IllegalArgumentException("Invoice not found");
        }
//        Payment payment = new Payment();
//
//        log.info("Checking if invoice exists.");
//        Invoice invoice = null;
//        if (request.getInvoice() != null) {
//            invoice = invoiceRepo.findById(request.getInvoice())
//                    .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
//            if (!invoice.getStatus().equals(InvoiceStatus.OPEN)) {
//                throw new IllegalArgumentException("Invoice is not in OPEN status, cannot process payment");
//            }
//            payment.setInvoice(invoice);
//        }
//        log.info("Valid invoice exists.");
//        // if attempt count > 5, mark invoice as VOID and do not allow new payment attempts
//        if (invoice.getAttemptCount() > 5) {
//            invoice.setStatus(InvoiceStatus.VOID);
//            invoiceRepo.save(invoice);
//            throw new IllegalArgumentException("Invoice has exceeded maximum payment attempts");
//        }
//        log.info("Creating payment request with following details:");
//        log.info("Invoice id: {}", request.getInvoice());
//        payment.setAmount(invoice.getAmountDue());
//        log.info("Set amount as {}", invoice.getAmountDue());
//        payment.setCurrency(invoice.getCurrency());
//        log.info("Set currency as {}", invoice.getCurrency());
//        payment.setPaymentMethod(request.getPaymentMethod());
//        log.info("Set payment method as {}", request.getPaymentMethod());
//        payment.setExternalTransactionId(request.getExternalTransactionId());
//        log.info("Set external transaction id as {}", request.getExternalTransactionId());
//        Instant processedTime = Instant.now();
//        payment.setProcessedAt(processedTime);
//        log.info("Set processed at as {}", processedTime);
//        payment.setStatus(PaymentStatus.PENDING);
//        log.info("Set status as {}", PaymentStatus.PENDING);
//
//        Payment savedPayment = paymentRepo.save(payment);
//        log.info("Payment request created with id: {}", savedPayment.getId());
//        invoice = savedPayment.getInvoice();
//        invoice.setAttemptCount(invoice.getAttemptCount() + 1);
//        return mapToResponse(savedPayment);
    }

    public PaymentResponse successfulPayment(UUID paymentId) {
        // check if payment exists
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        Invoice invoice = payment.getInvoice();
        // check if valid invoice exists
        if (invoice == null) {
            // should refund or void the payment, but for now just throw an error
            log.info("No valid invoice associated with payment id {}, refunding payment", paymentId);
            throw new IllegalArgumentException("No valid invoice associated with this payment");
        } else if (invoice.getStatus().equals(InvoiceStatus.DRAFT)) {
            log.info("Invoice associated with payment id {} is in DRAFT status, refunding payment", paymentId);
            throw new IllegalArgumentException("Cannot process payment for an invoice in DRAFT status");
        } else if (invoice.getStatus().equals(InvoiceStatus.PAID) || payment.getInvoice().getStatus().equals(InvoiceStatus.VOID)) {
            // should refund or void the payment, but for now just throw an error
            log.info("Invoice associated with payment id {} is in {} status, refunding payment", paymentId, invoice.getStatus());
            throw new IllegalArgumentException("Cannot process payment for an invoice in PAID or VOID status");
        } else {
            // update payment status to SUCCESS
            payment.setStatus(PaymentStatus.SUCCEEDED);
            Payment savedPayment = paymentRepo.save(payment);
            log.info("Payment with id {} marked as SUCCEEDED", paymentId);
            // update invoice status to PAID
            invoice.setStatus(InvoiceStatus.PAID);
            invoice.setPaidAt(payment.getProcessedAt());
            invoiceRepo.save(invoice);
            log.info("Invoice with id {} marked as PAID", invoice.getId());

            Subscription subscription = invoice.getSubscription();
            subscription.setStatus(SubscriptionStatus.ACTIVE);
            log.info("Subscription with id {} marked as ACTIVE", subscription.getId());
            subscriptionRepo.save(subscription);

            return mapToResponse(savedPayment);
        }
    }

    public PaymentResponse failedPayment(UUID paymentId) {
        // check if payment exists
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        Invoice invoice = payment.getInvoice();
        // check if valid invoice exists
        if (invoice == null) {
            throw new IllegalArgumentException("No valid invoice associated with this payment");
        }
        // update payment status to FAILED
        payment.setStatus(PaymentStatus.FAILED);
        Payment savedPayment = paymentRepo.save(payment);
        Invoice updatedInvoice = savedPayment.getInvoice();
        // if invoice is in DRAFT or OPEN status, increment attempt count and if attempt count
        // exceeds 5, mark invoice as VOID
        if (updatedInvoice.getStatus().equals(InvoiceStatus.OPEN)) {
            int attemptCount = updatedInvoice.getAttemptCount() + 1;
            updatedInvoice.setAttemptCount(attemptCount);
            if (attemptCount < 0 || attemptCount > 5) {
                updatedInvoice.setStatus(InvoiceStatus.VOID);
                invoiceRepo.save(updatedInvoice);
            }
        }
        log.info("Payment with id {} marked as FAILED", paymentId);

        return mapToResponse(savedPayment);
    }

    public List<PaymentResponse> getAllPayments() {
        return paymentRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PaymentResponse getPayment(UUID id) {
        return paymentRepo.findById(id)
                .map(this::mapToResponse)
                .orElse(null);
    }

    public PaymentResponse updatePayment(UUID id, PaymentUpdateRequest request) {
        Payment payment = paymentRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

        if (request.getInvoice() != null) {
            Invoice invoice = invoiceRepo.findById(request.getInvoice())
                    .orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
            payment.setInvoice(invoice);
        }

        if (request.getAmount() != null) {
            payment.setAmount(request.getAmount());
        }

        if (request.getCurrency() != null) {
            payment.setCurrency(request.getCurrency());
        }

        if (request.getPaymentMethod() != null) {
            payment.setPaymentMethod(request.getPaymentMethod());
        }

        if (request.getExternalTransactionId() != null) {
            payment.setExternalTransactionId(request.getExternalTransactionId());
        }

        if (request.getStatus() != null) {
            payment.setStatus(request.getStatus());
        }

        if (request.getProcessedAt() != null) {
            payment.setProcessedAt(request.getProcessedAt());
        }

        Payment savedPayment = paymentRepo.save(payment);
        return mapToResponse(savedPayment);
    }

    public void deletePayment(UUID id) {
        paymentRepo.deleteById(id);
    }

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        if (payment.getInvoice() != null) {
            response.setInvoice(payment.getInvoice().getId());
        }
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setExternalTransactionId(payment.getExternalTransactionId());
        response.setStatus(payment.getStatus());
        response.setProcessedAt(payment.getProcessedAt());
        return response;
    }
}

