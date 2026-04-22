package com.doanforces.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ProblemErrorCode implements BaseErrorCode {
    PROBLEM_NOT_FOUND(3001, "Problem not found", HttpStatus.NOT_FOUND),
    INVALID_TAG(3002, "Invalid tag", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus status;
}
