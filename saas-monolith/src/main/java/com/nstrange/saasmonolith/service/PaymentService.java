package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.PaymentCreateRequest;
import com.nstrange.saasmonolith.dto.PaymentResponse;
import com.nstrange.saasmonolith.dto.PaymentUpdateRequest;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.exception.ChargePilotException;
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
            if (invoice.getStatus().equals(InvoiceStatus.DRAFT)) {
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
                    invoice.setStatus(InvoiceStatus.OPEN);
                    invoiceRepo.save(invoice);
                    return mapToResponse(savedPayment);
                } else {
                    invoice.setStatus(InvoiceStatus.VOID);
                    invoiceRepo.save(invoice);
                    log.error("Invoice with id {} has exceeded maximum payment attempts and is now marked as VOID", invoice.getId());
                    throw new ChargePilotException(ErrorCode.INVOICE_PAYMENT_ATTEMPTS_EXCEEDED);
                }
            } else {
                log.error("Invoice with id {} is not in DRAFT status, cannot process payment", invoice.getId());
                throw new ChargePilotException(ErrorCode.INVOICE_STATUS_NOT_DRAFT);
            }
        } else {
            log.error("Invoice with id {} not found", request.getInvoice());
            throw new ChargePilotException(ErrorCode.INVOICE_NOT_FOUND_BY_ID);
        }
    }

    public PaymentResponse successfulPayment(UUID paymentId) {
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID));
        Invoice invoice = payment.getInvoice();
        if (invoice == null) {
            log.info("No valid invoice associated with payment id {}, refunding payment", paymentId);
            refundPayment(payment);
            throw new ChargePilotException(ErrorCode.PAYMENT_INVOICE_NULL);
        } else if (invoice.getStatus().equals(InvoiceStatus.DRAFT)) {
            log.info("Invoice associated with payment id {} is in DRAFT status, refunding payment", paymentId);
            refundPayment(payment);
            throw new ChargePilotException(ErrorCode.PAYMENT_INVOICE_STATUS_DRAFT);
        } else if (invoice.getStatus().equals(InvoiceStatus.PAID)) {
            log.info("Invoice associated with payment id {} is in PAID status, refunding payment", paymentId);
            refundPayment(payment);
            throw new ChargePilotException(ErrorCode.PAYMENT_INVOICE_STATUS_PAID);
        } else if (payment.getInvoice().getStatus().equals(InvoiceStatus.VOID)) {
            log.info("Invoice associated with payment id {} is in VOID status, refunding payment", paymentId);
            refundPayment(payment);
            throw new ChargePilotException(ErrorCode.PAYMENT_INVOICE_STATUS_VOID);
        } else {
            payment.setStatus(PaymentStatus.SUCCEEDED);
            Payment savedPayment = paymentRepo.save(payment);
            log.info("Payment with id {} marked as SUCCEEDED", paymentId);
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
        Payment payment = paymentRepo.findById(paymentId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID));
        Invoice invoice = payment.getInvoice();
        if (invoice == null) {
            throw new ChargePilotException(ErrorCode.PAYMENT_INVOICE_NULL);
        }
        payment.setStatus(PaymentStatus.FAILED);
        Payment savedPayment = paymentRepo.save(payment);
        Invoice updatedInvoice = savedPayment.getInvoice();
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
        log.info("Retrieving all payments");
        return paymentRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PaymentResponse getPayment(UUID id) {
        log.info("Retrieving payment with id {}", id);
        Payment payment = paymentRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID));
        return mapToResponse(payment);
    }

    public PaymentResponse updatePayment(UUID id, PaymentUpdateRequest request) {
        Payment payment = paymentRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID));

        if (request.getInvoice() != null) {
            Invoice invoice = invoiceRepo.findById(request.getInvoice())
                    .orElseThrow(() -> new ChargePilotException(ErrorCode.INVOICE_NOT_FOUND_BY_ID));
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
        log.info("Payment with id {} updated", id);
        return mapToResponse(savedPayment);
    }

    public void deletePayment(UUID id) {
        Payment payment = paymentRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID));
        log.info("Deleting payment with id {}", id);
        paymentRepo.deleteById(payment.getId());
    }

    private void refundPayment(Payment payment) {
        // Implement refund logic here, e.g., call payment gateway API to process the refund
        log.info("Refunding payment with id {}", payment.getId());
        payment.setStatus(PaymentStatus.REFUND_FIRED);
        paymentRepo.save(payment);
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