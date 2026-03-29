package com.roomsync.subscription.application;

import com.roomsync.shared.exception.SubscriptionException;
import com.roomsync.subscription.domain.BillingCycle;
import com.roomsync.subscription.domain.PaymentGateway;
import com.roomsync.subscription.domain.Plan;
import com.roomsync.subscription.domain.PlanRepository;
import com.roomsync.subscription.domain.PlanType;
import com.roomsync.subscription.domain.Subscription;
import com.roomsync.subscription.domain.SubscriptionRepository;
import com.roomsync.subscription.domain.SubscriptionStatus;
import com.roomsync.subscription.domain.Transaction;
import com.roomsync.subscription.domain.TransactionRepository;
import com.roomsync.subscription.domain.TransactionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentGateway paymentGateway;
    private final SubscriptionMapper subscriptionMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public SubscriptionDto getMySubscription(String userId) {
        Subscription subscription = subscriptionRepository.findByUserId(UUID.fromString(userId))
                .orElseThrow(() -> new SubscriptionException("SUB_001", "Subscription not found", HttpStatus.NOT_FOUND));
        return subscriptionMapper.toDto(subscription);
    }

    @Transactional(readOnly = true)
    public Page<TransactionDto> getMyTransactions(String userId, Pageable pageable) {
        return transactionRepository.findByUserId(UUID.fromString(userId), pageable)
                .map(subscriptionMapper::toDto);
    }

    @Transactional
    public PaymentInitializationResponse initializePayment(String userId, String email, InitializePaymentRequest request) {
        if (request.planType() == PlanType.FREE) {
            throw new SubscriptionException("SUB_002", "Cannot pay for a FREE plan", HttpStatus.BAD_REQUEST);
        }

        Plan plan = planRepository.findByPlanTypeAndBillingCycle(request.planType(), request.billingCycle())
                .orElseThrow(() -> new SubscriptionException("SUB_003", "Plan not found", HttpStatus.NOT_FOUND));

        String reference = UUID.randomUUID().toString();

        Transaction transaction = Transaction.builder()
                .userId(UUID.fromString(userId))
                .planType(plan.getPlanType())
                .billingCycle(plan.getBillingCycle())
                .amount(plan.getPrice())
                .currency(plan.getCurrency())
                .status(TransactionStatus.PENDING)
                .providerReference(reference)
                .build();

        transactionRepository.save(transaction);

        String authorizationUrl = paymentGateway.generatePaymentLink(email, plan.getPrice(), plan.getCurrency(), reference, request.callbackUrl());

        return PaymentInitializationResponse.builder()
                .authorizationUrl(authorizationUrl)
                .reference(reference)
                .build();
    }

    @Transactional
    public void processWebhook(String payload, String signature) {
        if (!paymentGateway.verifyWebhookSignature(payload, signature)) {
            throw new SubscriptionException("SUB_004", "Invalid webhook signature", HttpStatus.UNAUTHORIZED);
        }

        // This is a simplified webhook processor.
        // In a real Paystack implementation, we parse the JSON payload, check the event type (e.g. charge.success)
        // extract the reference, amount, customer ID, etc.
        // For the sake of this prompt, we assume we extract a `providerReference` successfully.

        // MOCK EXTRACTION
        String providerReference = extractReferenceFromPayload(payload);
        if (providerReference == null) return;

        Transaction transaction = transactionRepository.findByProviderReference(providerReference).orElse(null);
        if (transaction == null || transaction.getStatus() != TransactionStatus.PENDING) {
            return;
        }

        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setCompletedAt(Instant.now());
        transactionRepository.save(transaction);

        activateSubscription(transaction.getUserId().toString(), transaction.getPlanType(), transaction.getBillingCycle(), "mock_sub_id_" + providerReference);
    }

    @Transactional
    public void cancelSubscription(String userId) {
        Subscription subscription = subscriptionRepository.findByUserId(UUID.fromString(userId))
                .orElseThrow(() -> new SubscriptionException("SUB_001", "Subscription not found", HttpStatus.NOT_FOUND));

        if (subscription.getPlan().getPlanType() == PlanType.FREE) {
            throw new SubscriptionException("SUB_005", "Cannot cancel a FREE plan", HttpStatus.BAD_REQUEST);
        }

        if (subscription.getProviderSubscriptionId() != null) {
            paymentGateway.cancelSubscription(subscription.getProviderSubscriptionId());
        }

        subscription.setCancelAtPeriodEnd(true);
        subscriptionRepository.save(subscription);
    }

    @Transactional
    public void createFreeSubscription(String userId) {
        Plan freePlan = planRepository.findByPlanTypeAndBillingCycle(PlanType.FREE, BillingCycle.LIFETIME)
                .orElseThrow(() -> new SubscriptionException("SUB_003", "FREE plan not found", HttpStatus.INTERNAL_SERVER_ERROR));

        Subscription subscription = Subscription.builder()
                .userId(UUID.fromString(userId))
                .plan(freePlan)
                .status(SubscriptionStatus.ACTIVE)
                .currentPeriodStart(Instant.now())
                .currentPeriodEnd(Instant.now().plus(36500, ChronoUnit.DAYS)) // practically forever
                .build();

        subscriptionRepository.save(subscription);
    }

    private void activateSubscription(String userId, PlanType planType, BillingCycle billingCycle, String providerSubscriptionId) {
        Plan plan = planRepository.findByPlanTypeAndBillingCycle(planType, billingCycle)
                .orElseThrow(() -> new SubscriptionException("SUB_003", "Plan not found", HttpStatus.NOT_FOUND));

        Subscription subscription = subscriptionRepository.findByUserId(UUID.fromString(userId)).orElse(
                Subscription.builder().userId(UUID.fromString(userId)).build()
        );

        Instant now = Instant.now();
        Instant end = now;
        switch (billingCycle) {
            case WEEKLY -> end = now.plus(7, ChronoUnit.DAYS);
            case MONTHLY -> end = now.plus(30, ChronoUnit.DAYS);
            case YEARLY -> end = now.plus(365, ChronoUnit.DAYS);
            default -> end = now.plus(36500, ChronoUnit.DAYS);
        }

        subscription.setPlan(plan);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setCurrentPeriodStart(now);
        subscription.setCurrentPeriodEnd(end);
        subscription.setNextBillingDate(end);
        subscription.setProviderSubscriptionId(providerSubscriptionId);
        subscription.setCancelAtPeriodEnd(false);

        subscriptionRepository.save(subscription);
        eventPublisher.publishEvent(new SubscriptionEvents.SubscriptionActivatedEvent(subscription.getUserId(), subscription.getId()));
    }

    private String extractReferenceFromPayload(String payload) {
        // Mock parsing logic
        if (payload.contains("\"reference\":\"")) {
            int start = payload.indexOf("\"reference\":\"") + 13;
            int end = payload.indexOf("\"", start);
            return payload.substring(start, end);
        }
        return null;
    }
}
