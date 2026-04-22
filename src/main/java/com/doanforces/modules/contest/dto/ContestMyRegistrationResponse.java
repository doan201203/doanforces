package com.doanforces.modules.contest.dto;

import java.time.Instant;

public record ContestMyRegistrationResponse(
        String contestId,
        String title,
        Instant startTime,
        Instant endTime,
        boolean isPrivate,
        boolean isOfficial
) {
}
