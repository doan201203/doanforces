package com.doanforces.controller;

import com.doanforces.common.response.ApiResponse;
import com.doanforces.model.dto.user.LoginRequest;
import com.doanforces.model.dto.user.UserRegisterRequest;
import com.doanforces.model.dto.user.UserResponse;
import com.doanforces.modules.auth.service.OTPService;
import com.doanforces.modules.user.service.UserService;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;
    private final OTPService oTPService;

    public UserController(UserService userService, OTPService oTPService) {
        this.userService = userService;
        this.oTPService = oTPService;
    }

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody @Valid UserRegisterRequest userRegisterRequest) {

        return ApiResponse.success(userService.register(userRegisterRequest));
    }

    @PutMapping("/verify")
    public ApiResponse<?> verifyOTP(@RequestParam(name = "email") String email,
            @RequestParam(name = "code") String code) {
        oTPService.verifyOTP(email, code);
        return ApiResponse.success(null);
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@RequestBody @Valid LoginRequest loginRequest) {
        return ApiResponse.success(userService.login(loginRequest));
    }
}
