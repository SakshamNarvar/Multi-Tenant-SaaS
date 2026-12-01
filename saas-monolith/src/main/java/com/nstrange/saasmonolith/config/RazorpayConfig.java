package com.nstrange.saasmonolith.config;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RazorpayConfig {

    @Value("${razorpay.key.id}")
    private String apiKey;
    @Value("${razorpay.key.secret}")
    private String apiSecret;

    @Bean
    public RazorpayClient razorpayClient() throws RazorpayException {
        try {
            return new RazorpayClient(apiKey, apiSecret);
        } catch (Exception e) {
            throw new RazorpayException("Error initializing Razorpay client: " + e.getMessage(), e);
        }
    }
}
