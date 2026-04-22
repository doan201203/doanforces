package com.doanforces.modules.submission.dto;

import com.doanforces.common.enums.SubmissionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JudgeRealtimeEvent {
    private JudgeEventType eventType;
    private String submissionId;
    private String userId;
    private SubmissionStatus status;
    private Long timePassed;
    private Long memoryPassed;
    private String errorMessage;
    private Integer progress;
    private Instant timestamp;
}