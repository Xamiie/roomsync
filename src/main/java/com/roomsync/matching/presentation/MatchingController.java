package com.roomsync.matching.presentation;

import com.roomsync.matching.application.PreferenceDto;
import com.roomsync.matching.application.PreferenceService;
import com.roomsync.matching.application.UpdatePreferenceRequest;
import com.roomsync.shared.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me/preferences")
@RequiredArgsConstructor
public class MatchingController {

    private final PreferenceService preferenceService;

    @GetMapping
    public ApiResponse<PreferenceDto> getMyPreferences(@AuthenticationPrincipal UserDetails userDetails) {
        PreferenceDto dto = preferenceService.getMyPreferences(userDetails.getUsername());
        return ApiResponse.success(dto, "Preferences retrieved");
    }

    @PutMapping
    public ApiResponse<PreferenceDto> updateMyPreferences(@AuthenticationPrincipal UserDetails userDetails,
                                                          @Valid @RequestBody UpdatePreferenceRequest request) {
        PreferenceDto dto = preferenceService.updateMyPreferences(userDetails.getUsername(), request);
        return ApiResponse.success(dto, "Preferences updated successfully");
    }
}
