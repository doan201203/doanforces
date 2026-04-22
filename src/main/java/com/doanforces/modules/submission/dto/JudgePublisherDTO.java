package com.doanforces.modules.submission.dto;

import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.modules.submission.entity.Submission;

public record JudgePublisherDTO(String submissionId,
                                String userId,
                                JudgeEventType eventType,
                                SubmissionStatus status,
                                Long timePassed,
                                Long memoryPassed,
                                String errorMessage,
                                Integer progress) {
}
