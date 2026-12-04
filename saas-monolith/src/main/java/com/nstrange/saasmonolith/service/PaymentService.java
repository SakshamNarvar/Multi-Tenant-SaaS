package com.nstrange.saasmonolith.service;

import com.nstrange.saasmonolith.dto.PaymentCheckoutResponse;
import com.nstrange.saasmonolith.dto.PaymentResponse;
import com.nstrange.saasmonolith.dto.PaymentUpdateRequest;
import com.nstrange.saasmonolith.dto.VerifyCheckoutRequest;
import com.nstrange.saasmonolith.entity.*;
import com.nstrange.saasmonolith.exception.ChargePilotException;
import com.nstrange.saasmonolith.repository.InvoiceRepo;
import com.nstrange.saasmonolith.repository.PaymentRepo;
import com.nstrange.saasmonolith.repository.TenantMemberRepo;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class PaymentService {

    private final PaymentRepo paymentRepo;
    private final InvoiceRepo invoiceRepo;
    private final TenantMemberRepo tenantMemberRepo;
    private final RazorpayClient razorpayClient;
    private final String razorpayKeyId;
    private final String razorpayKeySecret;

    public PaymentService(
            PaymentRepo paymentRepo,
            InvoiceRepo invoiceRepo,
            TenantMemberRepo tenantMemberRepo,
            RazorpayClient razorpayClient,
            @Value("${razorpay.key.id}") String razorpayKeyId,
            @Value("${razorpay.key.secret}") String razorpayKeySecret) {
        this.paymentRepo = paymentRepo;
        this.invoiceRepo = invoiceRepo;
        this.tenantMemberRepo = tenantMemberRepo;
        this.razorpayClient = razorpayClient;
        this.razorpayKeyId = razorpayKeyId;
        this.razorpayKeySecret = razorpayKeySecret;
    }

    @Transactional
    public PaymentCheckoutResponse createPayment(String email, UUID invoiceId) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(email);
        Invoice invoice = lockInvoice(invoiceId);
        if (tenantId == null || invoice.getCustomer() == null || invoice.getCustomer().getTenant() == null
                || !tenantId.equals(invoice.getCustomer().getTenant().getId())) {
            throw new ChargePilotException(ErrorCode.INVOICE_NOT_FOUND_BY_ID);
        }
        if (invoice.getStatus() == InvoiceStatus.PAID) {
            throw new ChargePilotException(ErrorCode.PAYMENT_INVOICE_STATUS_PAID);
        }
        if (invoice.getStatus() == InvoiceStatus.VOID) {
            throw new ChargePilotException(ErrorCode.PAYMENT_INVOICE_STATUS_VOID);
        }
        if (invoice.getSubscription() == null) {
            throw new ChargePilotException(ErrorCode.INVOICE_SUBSCRIPTION_REQUIRED);
        }

        Payment payment = paymentRepo.findFirstByInvoice_IdAndRazorpayOrderIdIsNotNullOrderByProcessedAtDesc(invoiceId)
                .orElseGet(() -> createRazorpayOrder(invoice));
        return new PaymentCheckoutResponse(payment.getId(), payment.getRazorpayOrderId(), razorpayKeyId,
                inMinorUnits(payment.getAmount(), payment.getCurrency()), payment.getCurrency());
    }

    private Payment createRazorpayOrder(Invoice invoice) {
        JSONObject orderRequest = new JSONObject()
                .put("amount", inMinorUnits(invoice.getAmountDue(), invoice.getCurrency()))
                .put("currency", invoice.getCurrency())
                .put("receipt", invoice.getId().toString());

        try {
            Order order = razorpayClient.orders.create(orderRequest);
            Payment payment = new Payment();
            payment.setRazorpayOrderId(order.get("id").toString());
            payment.setInvoice(invoice);
            payment.setAmount(invoice.getAmountDue());
            payment.setCurrency(invoice.getCurrency());
            payment.setStatus(PaymentStatus.PENDING);
            payment.setProcessedAt(Instant.now());
            invoice.setAttemptCount(invoice.getAttemptCount() == null ? 1 : invoice.getAttemptCount() + 1);
            invoice.setStatus(InvoiceStatus.OPEN);
            return paymentRepo.save(payment);
        } catch (RazorpayException e) {
            log.warn("Razorpay order creation failed for invoice {}: {}", invoice.getId(), e.getMessage());
            throw new ChargePilotException(ErrorCode.RAZORPAY_ORDER_CREATION_FAILED);
        }
    }

    public void verifyCheckout(String email, UUID id, VerifyCheckoutRequest request) {
        Payment payment = findTenantPayment(email, id);
        if (payment.getRazorpayOrderId() == null) {
            throw new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID);
        }
        JSONObject attributes = new JSONObject()
                .put("razorpay_order_id", payment.getRazorpayOrderId())
                .put("razorpay_payment_id", request.paymentId())
                .put("razorpay_signature", request.signature());
        try {
            if (Utils.verifyPaymentSignature(attributes, razorpayKeySecret)) {
                return;
            }
        } catch (RazorpayException e) {
            log.warn("Razorpay Checkout verification failed for payment {}", id);
        }
        throw new ChargePilotException(ErrorCode.RAZORPAY_SIGNATURE_INVALID);
    }

    @Transactional
    public void successfulPayment(UUID paymentId, String razorpayPaymentId, String razorpaySignature,
                                  long amount, String currency, String method) {
        Invoice invoice = lockPaymentInvoice(paymentId);
        Payment payment = findPayment(paymentId);
        if (amount != inMinorUnits(payment.getAmount(), payment.getCurrency())
                || !payment.getCurrency().equals(currency)) {
            throw new ChargePilotException(ErrorCode.RAZORPAY_CAPTURE_MISMATCH);
        }
        if (payment.getStatus() == PaymentStatus.SUCCEEDED
                && razorpayPaymentId.equals(payment.getRazorpayPaymentId())) {
            return;
        }
        if (invoice.getStatus() != InvoiceStatus.OPEN) {
            log.error("Captured Razorpay payment {} requires reconciliation for invoice {} in status {}",
                    razorpayPaymentId, invoice.getId(), invoice.getStatus());
            throw new ChargePilotException(ErrorCode.INVOICE_STATUS_NOT_OPEN);
        }
        if (invoice.getSubscription() == null) {
            throw new ChargePilotException(ErrorCode.INVOICE_SUBSCRIPTION_REQUIRED);
        }

        Instant capturedAt = Instant.now();
        payment.setStatus(PaymentStatus.SUCCEEDED);
        payment.setRazorpayPaymentId(razorpayPaymentId);
        payment.setRazorpaySignature(razorpaySignature);
        payment.setPaymentMethod(method);
        payment.setProcessedAt(capturedAt);
        invoice.setStatus(InvoiceStatus.PAID);
        invoice.setAmountPaid(payment.getAmount());
        invoice.setPaidAt(capturedAt);
        invoice.getSubscription().setStatus(SubscriptionStatus.ACTIVE);
    }

    @Transactional
    public void failedPayment(UUID paymentId) {
        Invoice invoice = lockPaymentInvoice(paymentId);
        Payment payment = findPayment(paymentId);
        if (invoice.getStatus() == InvoiceStatus.OPEN && payment.getStatus() != PaymentStatus.SUCCEEDED) {
            payment.setStatus(PaymentStatus.FAILED);
        }
    }

    private Invoice lockPaymentInvoice(UUID paymentId) {
        UUID invoiceId = paymentRepo.findInvoiceIdByPaymentId(paymentId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_INVOICE_NULL));
        return lockInvoice(invoiceId);
    }

    private Invoice lockInvoice(UUID invoiceId) {
        return invoiceRepo.findLockedById(invoiceId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.INVOICE_NOT_FOUND_BY_ID));
    }

    private long inMinorUnits(BigDecimal amount, String currencyCode) {
        try {
            int digits = Currency.getInstance(currencyCode).getDefaultFractionDigits();
            long units = amount.movePointRight(digits).longValueExact();
            if (digits < 0 || units <= 0 || (digits == 3 && units % 10 != 0)) {
                throw new ChargePilotException(ErrorCode.RAZORPAY_AMOUNT_INVALID);
            }
            return units;
        } catch (ArithmeticException | IllegalArgumentException e) {
            throw new ChargePilotException(ErrorCode.RAZORPAY_AMOUNT_INVALID);
        }
    }

    public List<PaymentResponse> getAllPayments() {
        log.info("Retrieving all payments");
        return paymentRepo.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public PaymentResponse getPayment(UUID id) {
        return mapToResponse(findPayment(id));
    }

    public PaymentResponse getTenantPayment(String email, UUID id) {
        return mapToResponse(findTenantPayment(email, id));
    }

    private Payment findTenantPayment(String email, UUID id) {
        UUID tenantId = tenantMemberRepo.extractTenantIdFromEmail(email);
        if (tenantId == null) {
            throw new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID);
        }
        return paymentRepo.findByIdAndInvoice_Customer_Tenant_Id(id, tenantId)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID));
    }

    private Payment findPayment(UUID id) {
        return paymentRepo.findById(id)
                .orElseThrow(() -> new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID));
    }

    public UUID findPaymentIdByRazorpayOrderId(String razorpayOrderId) {
        Payment payment = paymentRepo.findPaymentByRazorpayOrderId(razorpayOrderId);
        if (payment == null) {
            throw new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID);
        }
        return payment.getId();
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
//            payment.setExternalTransactionId(request.getExternalTransactionId());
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

    private PaymentResponse mapToResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        if (payment.getInvoice() != null) {
            response.setInvoice(payment.getInvoice().getId());
        }
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setExternalTransactionId(payment.getRazorpayPaymentId());
        response.setStatus(payment.getStatus());
        response.setProcessedAt(payment.getProcessedAt());
        return response;
    }
}