package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.entity.ErrorCode;
import com.nstrange.saasmonolith.exception.ChargePilotException;
import com.nstrange.saasmonolith.service.PaymentService;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/webhook/razorpay")
public class RazorpayWebhookController {

    private final PaymentService paymentService;
    private final String razorpayWebhookSecret;

    public RazorpayWebhookController(PaymentService paymentService,
                                     @Value("${razorpay.webhook.secret}") String razorpayWebhookSecret) {
        this.paymentService = paymentService;
        this.razorpayWebhookSecret = razorpayWebhookSecret;
    }

    /**
     * Receives Razorpay webhook events.
     *
     * Razorpay signs every webhook POST with an HMAC-SHA256 of the raw payload
     * using the webhook secret. We verify this before processing anything.
     *
     * The Razorpay order ID links each event to the internal payment record.
     *
     * Relevant event types handled:
     *   - payment.captured → successfulPayment()
     *   - payment.failed   → failedPayment()
     */
    @PostMapping
    public ResponseEntity<String> handleWebhook(@RequestBody byte[] payload,
                                                @RequestHeader("X-Razorpay-Signature") String razorpaySignature) {
        log.info("Received Razorpay webhook event.");

        if (!isValidSignature(payload, razorpaySignature)) {
            log.warn("Razorpay webhook signature verification failed.");
            throw new ChargePilotException(ErrorCode.RAZORPAY_SIGNATURE_INVALID);
        }

        // Step 2: Parse the event
        JSONObject event = new JSONObject(new String(payload, StandardCharsets.UTF_8));
        String eventType = event.getString("event");
        log.info("Processing Razorpay webhook event type: {}", eventType);
        if (!"payment.captured".equals(eventType) && !"payment.failed".equals(eventType)) {
            return ResponseEntity.ok("Webhook received.");
        }
        JSONObject paymentEntity = event
                .getJSONObject("payload")
                .getJSONObject("payment")
                .getJSONObject("entity");
        String razorpayPaymentId = paymentEntity.getString("id");
        String razorpayOrderId   = paymentEntity.optString("order_id", null);

        // Step 3: Route to the appropriate handler
        switch (eventType) {
            case "payment.captured" -> {
                log.info("Handling payment.captured for Razorpay payment: {}", razorpayPaymentId);
                UUID paymentId = resolvePaymentId(razorpayOrderId);
                paymentService.successfulPayment(paymentId, razorpayPaymentId, razorpaySignature,
                        paymentEntity.getLong("amount"), paymentEntity.getString("currency"),
                        paymentEntity.optString("method", null));
                log.info("payment.captured handled for payment UUID: {}", paymentId);
            }
            case "payment.failed" -> {
                log.info("Handling payment.failed for Razorpay payment: {}", razorpayPaymentId);
                UUID paymentId = resolvePaymentId(razorpayOrderId);
                paymentService.failedPayment(paymentId);
                log.info("payment.failed handled for payment UUID: {}", paymentId);
            }
            default -> log.info("Unhandled Razorpay event type: {} — ignoring.", eventType);
        }
        // Razorpay expects a 200 OK to acknowledge receipt; anything else triggers retries.
        return ResponseEntity.status(HttpStatus.OK).body("Webhook received.");
    }

    private boolean isValidSignature(byte[] payload, String signature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpayWebhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] expected = HexFormat.of().formatHex(mac.doFinal(payload)).getBytes(StandardCharsets.US_ASCII);
            return MessageDigest.isEqual(expected, signature.getBytes(StandardCharsets.US_ASCII));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Unable to verify Razorpay webhook signature", e);
        }
    }

    /**
     * Resolves the internal Payment UUID from the Razorpay order ID.
     *
     * PaymentService.createPayment() stores the razorpayOrderId on the Payment entity.
     * PaymentService must expose: findPaymentIdByRazorpayOrderId(String orderId) -> UUID
     *
     * If the order ID is null or no matching Payment is found, we throw an error
     * so Razorpay will retry the webhook delivery.
     */
    private UUID resolvePaymentId(String razorpayOrderId) {
        if (razorpayOrderId == null || razorpayOrderId.isBlank()) {
            log.error("Razorpay webhook missing order_id — cannot resolve internal payment.");
            throw new ChargePilotException(ErrorCode.PAYMENT_NOT_FOUND_BY_ID);
        }
        return paymentService.findPaymentIdByRazorpayOrderId(razorpayOrderId);
    }
}
