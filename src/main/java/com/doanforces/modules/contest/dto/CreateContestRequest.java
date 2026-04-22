package com.doanforces.modules.contest.dto;

import java.time.Instant;

public record CreateContestRequest(String title, String description, Instant startTime, Instant endTime) {
}
