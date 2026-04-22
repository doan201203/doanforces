package com.doanforces.modules.submission.dto;

public interface ProblemAcceptedRateProjection {
    Long getTotalCount();
    String getProblemId();
    Long getAcceptedCount();
}
