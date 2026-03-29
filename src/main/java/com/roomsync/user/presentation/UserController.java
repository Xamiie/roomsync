package com.roomsync.user.presentation;

import com.roomsync.shared.response.ApiResponse;
import com.roomsync.user.application.PhotoConfirmRequest;
import com.roomsync.user.application.UpdateProfileRequest;
import com.roomsync.user.application.UserDto;
import com.roomsync.user.application.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/users/me")
    public ApiResponse<UserDto> getMe(@AuthenticationPrincipal UserDetails userDetails) {
        UserDto user = userService.getMe(userDetails.getUsername());
        return ApiResponse.success(user, "User profile retrieved successfully");
    }

    @PutMapping("/users/me")
    public ApiResponse<UserDto> updateMe(@AuthenticationPrincipal UserDetails userDetails,
                                         @Valid @RequestBody UpdateProfileRequest request) {
        UserDto user = userService.updateMe(userDetails.getUsername(), request);
        return ApiResponse.success(user, "User profile updated successfully");
    }

    @PostMapping("/users/me/photo/confirm")
    public ApiResponse<UserDto> confirmPhoto(@AuthenticationPrincipal UserDetails userDetails,
                                             @Valid @RequestBody PhotoConfirmRequest request) {
        UserDto user = userService.confirmPhoto(userDetails.getUsername(), request);
        return ApiResponse.success(user, "Profile photo confirmed");
    }

    @GetMapping("/admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<UserDto>> getAllUsers(Pageable pageable) {
        Page<UserDto> users = userService.getAllUsers(pageable);
        return ApiResponse.success(users, "Users retrieved successfully");
    }

    @PutMapping("/admin/users/{id}/lock")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> lockUser(@AuthenticationPrincipal UserDetails userDetails,
                                      @PathVariable String id) {
        userService.lockUser(userDetails.getUsername(), id);
        return ApiResponse.success(null, "User locked successfully");
    }

    @PutMapping("/admin/users/{id}/unlock")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> unlockUser(@AuthenticationPrincipal UserDetails userDetails,
                                        @PathVariable String id) {
        userService.unlockUser(userDetails.getUsername(), id);
        return ApiResponse.success(null, "User unlocked successfully");
    }
}
