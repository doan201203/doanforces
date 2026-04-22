package com.doanforces.modules.contest.dto;

public record ContestStandingDetailResponse(String contestStandingId, String displayId,
                                            Double score, boolean isAccepted,
                                            Integer submissionCount) {
}
