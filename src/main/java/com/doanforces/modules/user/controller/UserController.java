package com.doanforces.modules.user.controller;

import com.doanforces.common.response.ApiResponse;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.modules.auth.service.OTPService;
import com.doanforces.modules.auth.service.AuthService;

import com.doanforces.modules.user.dto.UserResponse;
import com.doanforces.modules.user.dto.UserUpdateRequest;
import com.doanforces.modules.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/users")
@Slf4j(topic = "USER-CONTROLLER")
public class UserController {

    private final UserService userService;

    public UserController(AuthService authService, OTPService oTPService, UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/check")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<?> check() {
        var o = SecurityContextHolder.getContext().getAuthentication();
        log.info(SecurityContextHolder.getContext().getAuthentication().getName());

        return ApiResponse.success("ok");
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ApiResponse<UserResponse> me(@AuthenticationPrincipal CustomUserDetails user) {
        return ApiResponse.success(userService.getCurrentUser(user));
    }

    @PostMapping("/me")
    public ApiResponse<UserResponse> updateUser(@AuthenticationPrincipal CustomUserDetails user,
            @RequestBody UserUpdateRequest request) {

        return ApiResponse.success(userService.updateUser(user, request));
    }
}
