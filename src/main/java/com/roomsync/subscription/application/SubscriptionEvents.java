package com.roomsync.subscription.application;

import java.util.UUID;

public class SubscriptionEvents {
    public record SubscriptionActivatedEvent(UUID userId, UUID subscriptionId) {}
    public record SubscriptionExpiredEvent(UUID userId, UUID subscriptionId) {}
}
