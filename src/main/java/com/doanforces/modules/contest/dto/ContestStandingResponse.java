package com.doanforces.modules.contest.dto;

import java.util.List;

public record ContestStandingResponse(String contestId, String username, Double score,
                                      List<ContestStandingDetailResponse> contestStandingDetails) {
}
