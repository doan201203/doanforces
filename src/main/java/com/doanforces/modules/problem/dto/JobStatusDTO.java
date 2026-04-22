package com.doanforces.modules.problem.dto;

import com.doanforces.common.enums.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobStatusDTO {
    private String jobId;
    private JobStatus status;
    private String message;
}