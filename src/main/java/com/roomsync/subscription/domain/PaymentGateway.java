package com.roomsync.subscription.domain;

public interface PaymentGateway {
    String generatePaymentLink(String email, Long amount, String currency, String reference, String callbackUrl);
    boolean verifyWebhookSignature(String payload, String signatureHeader);
    void cancelSubscription(String providerSubscriptionId);
}
