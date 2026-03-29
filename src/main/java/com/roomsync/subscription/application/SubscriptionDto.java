package com.roomsync.subscription.application;

import com.roomsync.subscription.domain.BillingCycle;
import com.roomsync.subscription.domain.PlanType;
import com.roomsync.subscription.domain.SubscriptionStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record SubscriptionDto(
        UUID id,
        UUID userId,
        PlanType planType,
        BillingCycle billingCycle,
        SubscriptionStatus status,
        Instant currentPeriodStart,
        Instant currentPeriodEnd,
        Instant nextBillingDate,
        boolean cancelAtPeriodEnd,
        Instant createdAt,
        Instant updatedAt
) {
}
