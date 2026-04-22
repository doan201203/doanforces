package com.doanforces.modules.submission.dto;

import com.doanforces.common.enums.Language;
import com.doanforces.common.enums.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SubmissionResponse {
    private String id;
    private String userId;
    private String username;
    private String problemId;
    private Language language;
    private String sourceCode;
    private SubmissionStatus status;
    private Long timePassed;
    private Long memoryPassed;
    private String errorMessage;
    private Instant createdAt;
}
