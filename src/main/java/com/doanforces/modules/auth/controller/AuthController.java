package com.doanforces.modules.auth.controller;

import com.doanforces.common.response.ApiResponse;
import com.doanforces.modules.auth.dto.LoginRequest;
import com.doanforces.modules.auth.dto.LoginResponse;
import com.doanforces.modules.auth.dto.RegisterRequest;
import com.doanforces.modules.auth.service.OTPService;
import com.doanforces.modules.user.dto.UserResponse;
import com.doanforces.modules.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;
    private final OTPService oTPService;

    public AuthController(AuthService authService, OTPService oTPService) {
        this.authService = authService;
        this.oTPService = oTPService;
    }

    @PostMapping("/register")
    public ApiResponse<UserResponse> register(@RequestBody @Valid RegisterRequest registerRequest) {

        return ApiResponse.success(authService.register(registerRequest));
    }

    @PutMapping("/verify")
    public ApiResponse<?> verifyOTP(@RequestParam(name = "email") String email,
                                    @RequestParam(name = "code") String code) {
        oTPService.verifyOTP(email, code);
        return ApiResponse.success(null);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest loginRequest) {

        LoginResponse result = authService.login(loginRequest);
        ResponseCookie cookie = authService.createRefreshTokenCookie(result.refreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(result));
    }

    @PostMapping("/login-google/exchange")
    public ResponseEntity<ApiResponse<LoginResponse>> exchange(@RequestParam(name="code") String code) {

        LoginResponse result = authService.login(code);
        ResponseCookie cookie = authService.createRefreshTokenCookie(result.refreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(result));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String accessToken,
                                    @CookieValue(value = "refreshToken", required = false) String refreshToken
                                    ) {
        authService.logout(accessToken, refreshToken);
        return ApiResponse.success(null);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@CookieValue(value = "refreshToken") String code) {

        LoginResponse result = authService.refresh(code);
        ResponseCookie cookie = authService.createRefreshTokenCookie(result.refreshToken());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(result));
    }
}
