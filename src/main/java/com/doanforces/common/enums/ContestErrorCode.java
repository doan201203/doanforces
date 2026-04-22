package com.doanforces.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ContestErrorCode implements BaseErrorCode {

    CONTEST_NOT_FOUND(4001, "Contest not found", HttpStatus.NOT_FOUND),
    CONTEST_ALREADY_REGISTERED(4002, "Contest already registered", HttpStatus.BAD_REQUEST),
    CONTEST_PROBLEM_ALREADY_EXISTS(4003, "Problem already exists in contest", HttpStatus.BAD_REQUEST),
    DISPLAY_ID_ALREADY_EXISTS(4004, "Display ID already exists in contest", HttpStatus.BAD_REQUEST),
    SUBMISSION_OUT_OF_CONTEST_TIME(4005, "Out of contest time", HttpStatus.BAD_REQUEST),
    USER_NOT_IN_CONTEST(4006, "User not in contest", HttpStatus.NOT_FOUND);

    private final int code;
    private final String message;
    private final HttpStatus status;
}