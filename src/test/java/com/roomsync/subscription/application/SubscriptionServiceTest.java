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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;
    @Mock
    private PlanRepository planRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private PaymentGateway paymentGateway;
    @Mock
    private SubscriptionMapper subscriptionMapper;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void initializePaymentThrowsIfFreePlan() {
        InitializePaymentRequest request = new InitializePaymentRequest(PlanType.FREE, BillingCycle.LIFETIME, "url");
        assertThrows(SubscriptionException.class, () -> subscriptionService.initializePayment(UUID.randomUUID().toString(), "email", request));
    }

    @Test
    void initializePaymentCreatesTransactionAndReturnsUrl() {
        InitializePaymentRequest request = new InitializePaymentRequest(PlanType.BASIC, BillingCycle.MONTHLY, "url");
        Plan plan = Plan.builder().planType(PlanType.BASIC).billingCycle(BillingCycle.MONTHLY).price(499900L).currency("NGN").build();
        when(planRepository.findByPlanTypeAndBillingCycle(PlanType.BASIC, BillingCycle.MONTHLY)).thenReturn(Optional.of(plan));
        when(paymentGateway.generatePaymentLink(any(), any(), any(), any(), any())).thenReturn("auth_url");

        PaymentInitializationResponse response = subscriptionService.initializePayment(UUID.randomUUID().toString(), "email", request);

        verify(transactionRepository).save(any(Transaction.class));
        assert("auth_url".equals(response.authorizationUrl()));
    }
}
