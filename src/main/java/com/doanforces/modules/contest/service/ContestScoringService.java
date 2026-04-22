package com.doanforces.modules.contest.service;

import com.doanforces.modules.contest.dto.SubmissionJudgedEvent;
import com.doanforces.modules.contest.entity.ContestMode;
import com.doanforces.modules.contest.strategy.ContestScoringStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ContestScoringService {

    private final Map<ContestMode, ContestScoringStrategy> strategyMap;

    public ContestScoringService(List<ContestScoringStrategy> strategies) {
        this.strategyMap = strategies.stream().collect(
                Collectors.toMap(ContestScoringStrategy::getContestMode,
                        Function.identity())
        );
    }

    public void updateRank(SubmissionJudgedEvent event) {
        var strategy = strategyMap.get(event.contestMode());
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported contest mode: " + event.contestMode());
        }
        strategy.calculateScore(event);
    }
}
