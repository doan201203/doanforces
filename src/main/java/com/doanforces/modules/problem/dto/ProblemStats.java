package com.doanforces.modules.problem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProblemStats {
    private long acceptedCount;
    private long totalCount;
    private double acceptedRate;

    public ProblemStats(long acceptedCount, long totalCount) {
        this.acceptedCount = acceptedCount;
        this.totalCount = totalCount;
        this.acceptedRate = totalCount == 0 ? 0.0 : (acceptedCount * 1.0 / totalCount);
    }

}