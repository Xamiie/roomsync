package com.roomsync.subscription.application;

import com.roomsync.subscription.domain.BillingCycle;
import com.roomsync.subscription.domain.PlanType;
import jakarta.validation.constraints.NotNull;

public record InitializePaymentRequest(
        @NotNull PlanType planType,
        @NotNull BillingCycle billingCycle,
        String callbackUrl
) {
}
