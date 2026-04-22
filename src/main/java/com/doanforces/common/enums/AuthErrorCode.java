package com.doanforces.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements BaseErrorCode {

    UNAUTHORIZED(1001, "Email or password incorrect", HttpStatus.UNAUTHORIZED),
    ACCESS_DENIED(1002, "Access denied", HttpStatus.FORBIDDEN),
    TOKEN_INVALID(1003, "Invalid JWT token", HttpStatus.UNAUTHORIZED),
    OTP_INVALID(1004, "Invalid OTP", HttpStatus.UNAUTHORIZED),
    ACCOUNT_INACTIVE(1005, "Account not activated", HttpStatus.UNAUTHORIZED),
    RTOKEN_NOT_FOUND(1007, "Refresh token not found", HttpStatus.NOT_FOUND);

    private final int code;
    private final String message;
    private final HttpStatus status;
}
