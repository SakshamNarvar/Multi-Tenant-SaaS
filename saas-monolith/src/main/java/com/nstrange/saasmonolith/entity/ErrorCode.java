package com.nstrange.saasmonolith.entity;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    AUTH_USER_EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "user.email.duplicate"),

    AUTH_USER_EMAIL_REQUIRED(HttpStatus.BAD_REQUEST, "user.email.required"),
    AUTH_USER_PASSWORD_REQUIRED(HttpStatus.BAD_REQUEST, "user.password.required"),
    AUTH_USER_NOT_FOUND_BY_ID(HttpStatus.NOT_FOUND, "user.not.found.by.id"),
    AUTH_USER_NOT_FOUND_BY_EMAIL(HttpStatus.NOT_FOUND, "user.not.found.by.email"),

    CUSTOMER_NOT_FOUND_BY_ID(HttpStatus.NOT_FOUND, "customer.not.found.by.id"),
    CUSTOMER_NOT_FOUND_BY_TENANT(HttpStatus.NOT_FOUND, "customer.not.found.by.tenant"),

    INVOICE_CUSTOMER_REQUIRED(HttpStatus.BAD_REQUEST, "invoice.customer.required"),
    INVOICE_STATUS_REQUIRED(HttpStatus.BAD_REQUEST, "invoice.status.required"),
    INVOICE_STATUS_NOT_DRAFT(HttpStatus.BAD_REQUEST, "invoice.status.not.draft"),
    INVOICE_STATUS_NOT_OPEN(HttpStatus.BAD_REQUEST, "invoice.status.not.open"),
    INVOICE_SUBSCRIPTION_REQUIRED(HttpStatus.BAD_REQUEST, "invoice.subscription.required"),
    INVOICE_NOT_FOUND_BY_ID(HttpStatus.NOT_FOUND, "invoice.not.found.by.id"),
    INVOICE_PAYMENT_ATTEMPTS_EXCEEDED(HttpStatus.BAD_REQUEST, "invoice.payment.attempts.exceeded"),

    PAYMENT_NOT_FOUND_BY_ID(HttpStatus.NOT_FOUND, "payment.not.found.by.id"),
    PAYMENT_INVOICE_NULL(HttpStatus.BAD_REQUEST, "payment.invoice.null"),
    PAYMENT_INVOICE_STATUS_DRAFT(HttpStatus.BAD_REQUEST, "payment.invoice.status.draft"),
    PAYMENT_INVOICE_STATUS_PAID(HttpStatus.BAD_REQUEST, "payment.invoice.status.paid"),
    PAYMENT_INVOICE_STATUS_VOID(HttpStatus.BAD_REQUEST, "payment.invoice.status.void"),

    PLAN_NOT_FOUND_BY_ID(HttpStatus.NOT_FOUND, "plan.not.found.by.id"),
    PLAN_NOT_ACTIVE(HttpStatus.BAD_REQUEST, "plan.not.active"),

    RAZORPAY_ORDER_CREATION_FAILED(HttpStatus.BAD_REQUEST, "razorpay.order.creation.failed"),
    RAZORPAY_AMOUNT_INVALID(HttpStatus.BAD_REQUEST, "razorpay.amount.invalid"),
    RAZORPAY_CAPTURE_MISMATCH(HttpStatus.BAD_REQUEST, "razorpay.capture.mismatch"),
    RAZORPAY_SIGNATURE_INVALID(HttpStatus.BAD_REQUEST, "razorpay.signature.invalid"),
    RAZORPAY_REFUND_FAILED(HttpStatus.BAD_REQUEST, "razorpay.refund.failed"),
    SUBSCRIPTION_NOT_FOUND_BY_ID(HttpStatus.NOT_FOUND, "subscription.not.found.by.id"),
    SUBSCRIPTION_NOT_FOUND_BY_CUSTOMER(HttpStatus.NOT_FOUND, "subscription.not.found.by.customer"),
    SUBSCRIPTION_ALREADY_EXISTS(HttpStatus.CONFLICT, "subscription.already.exists"),

    TENANT_NOT_FOUND_BY_ID(HttpStatus.NOT_FOUND, "tenant.not.found.by.id"),
    TENANT_NAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "tenant.name.duplicate"),
    TENANT_EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "tenant.email.duplicate"),
    TENANT_NUMBER_ALREADY_EXISTS(HttpStatus.CONFLICT, "tenant.number.duplicate"),
    TENANT_ADDRESS_ALREADY_EXISTS(HttpStatus.CONFLICT, "tenant.address.duplicate"),
    TENANT_WEBSITE_ALREADY_EXISTS(HttpStatus.CONFLICT, "tenant.website.duplicate"),
    TENANT_DOMAIN_ALREADY_EXISTS(HttpStatus.CONFLICT, "tenant.domain.duplicate"),

    TENANT_MEMBER_EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "tenant.member.email.duplicate"),
    TENANT_MEMBER_ID_NOT_FOUND(HttpStatus.NOT_FOUND, "tenant.member.not.found.by.id"),
    TENANT_MEMBER_EMAIL_NOT_FOUND(HttpStatus.NOT_FOUND, "tenant.member.not.found.by.email"),
    TENANT_MEMBER_ADMIN_EMAIL_NOT_FOUND(HttpStatus.NOT_FOUND, "tenant.member.admin.not.found.by.email"),
    TENANT_MEMBER_ROLE_MAPPING_ERROR(HttpStatus.BAD_REQUEST, "tenant.member.role.mapping.error"),

    OTP_NOT_FOUND_BY_EMAIL(HttpStatus.NOT_FOUND, "otp.not.found.by.email"),
    OTP_EXPIRED(HttpStatus.BAD_REQUEST, "otp.expired"),
    OTP_INVALID(HttpStatus.BAD_REQUEST, "otp.invalid"),
    OTP_ATTEMPTS_EXCEEDED(HttpStatus.BAD_REQUEST, "otp.attempts.exceeded"),

    SYSADMIN_SECURE_KEY_MISMATCH(HttpStatus.FORBIDDEN, "sysadmin.secure.key.mismatch"),
    TEST_ERROR(HttpStatus.BAD_REQUEST, "test.error");

    private final HttpStatus status;
    private final String messageKey;

    ErrorCode(HttpStatus status, String messageKey) {
        this.status = status;
        this.messageKey = messageKey;
    }
}
