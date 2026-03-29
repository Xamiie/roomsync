package com.roomsync.subscription.infrastructure;

import com.roomsync.shared.annotation.FeatureKey;
import com.roomsync.shared.annotation.RequiresFeature;
import com.roomsync.shared.exception.SubscriptionException;
import com.roomsync.subscription.domain.PlanType;
import com.roomsync.subscription.domain.Subscription;
import com.roomsync.subscription.domain.SubscriptionRepository;
import com.roomsync.subscription.domain.SubscriptionStatus;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumSet;
import java.util.UUID;

@Aspect
@Component
@RequiredArgsConstructor
public class FeatureAccessAspect {

    private final SubscriptionRepository subscriptionRepository;

    @Before("@annotation(requiresFeature)")
    @Transactional(readOnly = true)
    public void checkFeatureAccess(JoinPoint joinPoint, RequiresFeature requiresFeature) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetails)) {
            throw new SubscriptionException("SUB_006", "User not authenticated", HttpStatus.UNAUTHORIZED);
        }

        String userId = ((UserDetails) authentication.getPrincipal()).getUsername();
        FeatureKey feature = requiresFeature.value();

        Subscription subscription = subscriptionRepository.findByUserId(UUID.fromString(userId))
                .orElse(null);

        PlanType planType = PlanType.FREE;
        if (subscription != null && subscription.getStatus() == SubscriptionStatus.ACTIVE && subscription.getCurrentPeriodEnd().isAfter(Instant.now())) {
            planType = subscription.getPlan().getPlanType();
        }

        if (!hasFeatureAccess(planType, feature)) {
            throw new SubscriptionException("SUB_001", "Upgrade your plan to access this feature: " + feature.name(), HttpStatus.FORBIDDEN);
        }
    }

    private boolean hasFeatureAccess(PlanType planType, FeatureKey feature) {
        switch (planType) {
            case PRO:
                return true; // PRO has everything
            case BASIC:
                return EnumSet.of(FeatureKey.UNLIMITED_MESSAGES, FeatureKey.EXTRA_LISTINGS, FeatureKey.BOOST).contains(feature);
            case FREE:
                return false; // FREE has none of these premium features
            default:
                return false;
        }
    }
}
