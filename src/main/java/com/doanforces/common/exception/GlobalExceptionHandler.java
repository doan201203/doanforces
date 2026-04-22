package com.doanforces.common.exception;

import com.doanforces.common.enums.BaseErrorCode;
import com.doanforces.common.enums.SystemErrorCode;
import com.doanforces.common.response.ApiResponse;
import com.doanforces.common.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.Instant;

@RestControllerAdvice
@Slf4j(topic = "GLOBAL-EXCEPTION")
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<?> handleBusinessException(BusinessException exception, WebRequest request) {

        ErrorResponse error = ErrorResponse.builder()
                .code(exception.getErrorCode().getCode())
                .error(exception.getErrorCode().getStatus().getReasonPhrase())
                .message(exception.getMessage())
                .timestamp(Instant.now())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();

        return ApiResponse.error(error);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<?> handleUncheckedException(Exception exception, WebRequest request) {

        log.error(exception.getMessage());
        ErrorResponse response = buildErrorCodeResponse(SystemErrorCode.INTERNAL_ERROR, request);

        return ApiResponse.error(response);
    }

    private ErrorResponse buildErrorCodeResponse(BaseErrorCode errorCode, WebRequest request) {
        return ErrorResponse.builder()
                .code(errorCode.getCode())
                .error(errorCode.getStatus().getReasonPhrase())
                .message(errorCode.getMessage())
                .timestamp(Instant.now())
                .path(request.getDescription(false).replace("uri=", ""))
                .build();
    }
}
