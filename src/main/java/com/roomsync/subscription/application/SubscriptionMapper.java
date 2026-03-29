package com.roomsync.subscription.application;

import com.roomsync.subscription.domain.Subscription;
import com.roomsync.subscription.domain.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {
    @Mapping(target = "planType", source = "plan.planType")
    @Mapping(target = "billingCycle", source = "plan.billingCycle")
    SubscriptionDto toDto(Subscription subscription);

    TransactionDto toDto(Transaction transaction);
}
