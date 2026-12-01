package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.config.SecurityConfig;
import com.nstrange.saasmonolith.service.AuthUserServiceImpl;
import com.nstrange.saasmonolith.service.JwtService;
import com.nstrange.saasmonolith.service.PaymentService;
import com.razorpay.Utils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RazorpayWebhookController.class,
        properties = "razorpay.webhook.secret=" + RazorpayWebhookControllerTests.WEBHOOK_SECRET)
@Import(SecurityConfig.class)
class RazorpayWebhookControllerTests {

    static final String WEBHOOK_SECRET = "test-webhook-secret";
    private static final String WEBHOOK_PATH = "/webhook/razorpay";
    private static final String SIGNATURE_HEADER = "X-Razorpay-Signature";
    private static final String CAPTURED_EVENT = """
            {
              "event": "payment.captured",
              "payload": {"payment": {"entity": {"id": "pay_test", "order_id": "order_test",
              "amount": 19900, "currency": "INR", "method": "upi", "description": "Invoice in ₹"}}}
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AuthUserServiceImpl authUserService;

    @Test
    void acceptsValidSignatureWithoutJwt() throws Exception {
        UUID paymentId = UUID.randomUUID();
        when(paymentService.findPaymentIdByRazorpayOrderId("order_test")).thenReturn(paymentId);
        String signature = Utils.getHash(CAPTURED_EVENT, WEBHOOK_SECRET);

        mockMvc.perform(post(WEBHOOK_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CAPTURED_EVENT.getBytes(StandardCharsets.UTF_8))
                        .header(SIGNATURE_HEADER, signature))
                .andExpect(status().isOk());

        verify(paymentService).successfulPayment(paymentId, "pay_test", signature, 19900, "INR", "upi");
    }

    @Test
    void rejectsInvalidSignatureBeforeUpdatingPayment() throws Exception {
        String signature = Utils.getHash(CAPTURED_EVENT + " ", WEBHOOK_SECRET);

        mockMvc.perform(post(WEBHOOK_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CAPTURED_EVENT.getBytes(StandardCharsets.UTF_8))
                        .header(SIGNATURE_HEADER, signature))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(paymentService);
    }

    @Test
    void rejectsMissingSignature() throws Exception {
        mockMvc.perform(post(WEBHOOK_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CAPTURED_EVENT.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(paymentService);
    }

    @Test
    void requiresAuthenticationForGetOnWebhookPath() throws Exception {
        mockMvc.perform(get(WEBHOOK_PATH)).andExpect(status().isForbidden());
    }
}
