package com.doanforces.modules.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import com.doanforces.common.enums.Language;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JudgeTask {
    private String submissionId;
    private String userId;
    private String problemId;
    private Language language;
    private String sourceCode;
    private Long timeLimit;
    private Long memoryLimit;
    private String contestId;
}
