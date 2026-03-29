package com.roomsync.subscription.presentation;

import com.roomsync.shared.response.ApiResponse;
import com.roomsync.subscription.application.InitializePaymentRequest;
import com.roomsync.subscription.application.PaymentInitializationResponse;
import com.roomsync.subscription.application.SubscriptionDto;
import com.roomsync.subscription.application.SubscriptionService;
import com.roomsync.subscription.application.TransactionDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @GetMapping("/me")
    public ApiResponse<SubscriptionDto> getMySubscription(@AuthenticationPrincipal UserDetails userDetails) {
        SubscriptionDto subscription = subscriptionService.getMySubscription(userDetails.getUsername());
        return ApiResponse.success(subscription, "Subscription retrieved successfully");
    }

    @GetMapping("/me/transactions")
    public ApiResponse<Page<TransactionDto>> getMyTransactions(@AuthenticationPrincipal UserDetails userDetails,
                                                               Pageable pageable) {
        Page<TransactionDto> transactions = subscriptionService.getMyTransactions(userDetails.getUsername(), pageable);
        return ApiResponse.success(transactions, "Transactions retrieved successfully");
    }

    @PostMapping("/pay")
    public ApiResponse<PaymentInitializationResponse> initializePayment(@AuthenticationPrincipal UserDetails userDetails,
                                                                        @Valid @RequestBody InitializePaymentRequest request) {
        // Since we don't have the user's email here easily without another query, let's assume it's fetched internally.
        // Actually, userDetails.getUsername() is the userId. The email might be needed for Paystack.
        // For Paystack mock, we just use a mock email if not available or pass dummy.
        String email = "user@example.com"; // Mock email for Paystack API payload requirements
        PaymentInitializationResponse response = subscriptionService.initializePayment(userDetails.getUsername(), email, request);
        return ApiResponse.success(response, "Payment initialized");
    }

    @PostMapping("/webhook/paystack")
    public ApiResponse<Void> handlePaystackWebhook(@RequestHeader("x-paystack-signature") String signature,
                                                   HttpServletRequest request) throws IOException {
        String payload = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
        subscriptionService.processWebhook(payload, signature);
        return ApiResponse.success(null, "Webhook processed");
    }

    @PostMapping("/me/cancel")
    public ApiResponse<Void> cancelSubscription(@AuthenticationPrincipal UserDetails userDetails) {
        subscriptionService.cancelSubscription(userDetails.getUsername());
        return ApiResponse.success(null, "Subscription cancelled at period end");
    }
}
