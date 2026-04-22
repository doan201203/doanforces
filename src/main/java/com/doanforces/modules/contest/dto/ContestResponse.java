package com.doanforces.modules.contest.dto;

import com.doanforces.modules.contest.enums.ContestStatus;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContestResponse {

    private String id;
    private String title;
    private String description;
    private Instant startTime;
    private Instant endTime;
    private boolean isPrivate;
    private String author;
    private ContestStatus status;
    private Long participantCount;
    private Long problemCount;
    private boolean isRegistered;
}