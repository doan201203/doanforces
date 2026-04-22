package com.doanforces.modules.contest.dto;

import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.modules.contest.entity.ContestMode;

public record SubmissionJudgedEvent(String submissionId, String userId, String problemId,
                                    String contestId, SubmissionStatus status,
                                    Long memoryPassed, Long timePassed, ContestMode contestMode) {
}
