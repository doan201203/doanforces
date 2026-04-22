package com.doanforces.modules.contest.strategy;

import com.doanforces.modules.contest.dto.SubmissionJudgedEvent;
import com.doanforces.modules.contest.entity.Contest;
import com.doanforces.modules.contest.entity.ContestMode;

public interface ContestScoringStrategy {
    void calculateScore(SubmissionJudgedEvent judgedEvent);
    ContestMode getContestMode();
}
