package com.roomsync.matching.application;

import com.roomsync.user.UserProfileUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserProfileEventListener {

    private final MatchingService matchingService;

    @Async
    @EventListener
    public void handleUserProfileUpdated(UserProfileUpdatedEvent event) {
        matchingService.recomputeScoresForUser(event.userId());
    }
}
