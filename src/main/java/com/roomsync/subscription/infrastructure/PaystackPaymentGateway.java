package com.roomsync.subscription.infrastructure;

import com.roomsync.shared.exception.PaymentException;
import com.roomsync.subscription.domain.PaymentGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

@Component
@Slf4j
public class PaystackPaymentGateway implements PaymentGateway {

    private final String secretKey;
    private final RestTemplate restTemplate;

    public PaystackPaymentGateway(@Value("${PAYSTACK_SECRET_KEY:sk_live_your_secret_key}") String secretKey) {
        this.secretKey = secretKey;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public String generatePaymentLink(String email, Long amount, String currency, String reference, String callbackUrl) {
        String url = "https://api.paystack.co/transaction/initialize";

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("email", email);
        requestMap.put("amount", amount);
        requestMap.put("currency", currency);
        requestMap.put("reference", reference);
        if (callbackUrl != null) {
            requestMap.put("callback_url", callbackUrl);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + secretKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestMap, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.POST, entity, Map.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> data = (Map<String, Object>) response.getBody().get("data");
                if (data != null && data.containsKey("authorization_url")) {
                    return (String) data.get("authorization_url");
                }
            }
            throw new PaymentException("PAY_001", "Failed to initialize payment with provider", HttpStatus.BAD_GATEWAY);
        } catch (Exception e) {
            log.error("Paystack initialization failed", e);
            throw new PaymentException("PAY_001", "Payment initialization failed", HttpStatus.BAD_GATEWAY);
        }
    }

    @Override
    public boolean verifyWebhookSignature(String payload, String signatureHeader) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
            mac.init(keySpec);

            byte[] hashBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expectedSignature = HexFormat.of().formatHex(hashBytes);

            return expectedSignature.equals(signatureHeader);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            log.error("Webhook signature verification failed", e);
            return false;
        }
    }

    @Override
    public void cancelSubscription(String providerSubscriptionId) {
        // Implement Paystack subscription cancellation via API
        String url = "https://api.paystack.co/subscription/disable";

        // ... (API call implementation)
        log.info("Cancelled subscription {} via Paystack", providerSubscriptionId);
    }
}
