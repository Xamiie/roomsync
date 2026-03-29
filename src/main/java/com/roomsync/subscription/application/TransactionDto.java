package com.roomsync.subscription.application;

import com.roomsync.subscription.domain.BillingCycle;
import com.roomsync.subscription.domain.PlanType;
import com.roomsync.subscription.domain.TransactionStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record TransactionDto(
        UUID id,
        UUID userId,
        UUID subscriptionId,
        PlanType planType,
        BillingCycle billingCycle,
        Long amount,
        String currency,
        TransactionStatus status,
        String providerReference,
        Instant createdAt,
        Instant completedAt
) {
}
