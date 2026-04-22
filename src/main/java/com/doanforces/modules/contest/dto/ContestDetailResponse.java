package com.doanforces.modules.contest.dto;

import java.time.Instant;
import java.util.List;

public record ContestDetailResponse(ContestResponse contest, List<ContestProblemResponse> problems, boolean isRegistered) {
}
