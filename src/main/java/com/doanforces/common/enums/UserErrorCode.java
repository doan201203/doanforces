package com.doanforces.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements BaseErrorCode {

    USER_NOT_FOUND(2001, "User not found", HttpStatus.NOT_FOUND),
    USER_EXISTED(2002, "User existed", HttpStatus.BAD_REQUEST),
    USER_INACTIVATED(2003, "User inactivated", HttpStatus.UNAUTHORIZED);

    private final int code;
    private final String message;
    private final HttpStatus status;
}