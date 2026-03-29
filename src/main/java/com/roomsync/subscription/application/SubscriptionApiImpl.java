package com.roomsync.subscription.application;

import com.roomsync.subscription.SubscriptionApi;
import com.roomsync.subscription.domain.PlanType;
import com.roomsync.subscription.domain.Subscription;
import com.roomsync.subscription.domain.SubscriptionRepository;
import com.roomsync.subscription.domain.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionApiImpl implements SubscriptionApi {

    private final SubscriptionRepository subscriptionRepository;

    @Override
    public boolean hasActivePremiumPlan(String userId) {
        Subscription subscription = subscriptionRepository.findByUserId(UUID.fromString(userId))
                .orElse(null);

        if (subscription != null && subscription.getStatus() == SubscriptionStatus.ACTIVE
                && subscription.getCurrentPeriodEnd().isAfter(Instant.now())) {

            PlanType planType = subscription.getPlan().getPlanType();
            return planType == PlanType.BASIC || planType == PlanType.PRO;
        }
        return false;
    }
}
