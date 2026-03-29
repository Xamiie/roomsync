package com.roomsync.subscription.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlanRepository extends JpaRepository<Plan, UUID> {
    Optional<Plan> findByPlanTypeAndBillingCycle(PlanType planType, BillingCycle billingCycle);
}
