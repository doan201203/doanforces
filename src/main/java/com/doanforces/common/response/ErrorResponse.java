package com.doanforces.common.response;

import lombok.*;

import java.io.Serializable;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ErrorResponse implements Serializable {
    private int code;
    private String error;
    private String message;
    private Instant timestamp;
    private String path;
}
