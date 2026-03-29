package com.roomsync.subscription.application;

import com.roomsync.user.UserCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventHandler {

    private final SubscriptionService subscriptionService;

    @Async
    @EventListener
    public void onUserCreated(UserCreatedEvent event) {
        subscriptionService.createFreeSubscription(event.userId().toString());
    }
}
