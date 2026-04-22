package com.doanforces.modules.contest.mapper;

import com.doanforces.modules.contest.dto.ContestResponse;
import com.doanforces.modules.contest.dto.CreateContestRequest;
import com.doanforces.modules.contest.entity.Contest;
import com.doanforces.modules.contest.enums.ContestStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface ContestMapper {

    Contest toContest(CreateContestRequest request);

    @Mapping(target = "author", source = "author.username")
    @Mapping(target = "status", expression = "java(getContestStatus(contest))")
    ContestResponse toResponse(Contest contest);

    default ContestStatus getContestStatus(Contest contest) {
        var startTime = contest.getStartTime();
        var endTime = contest.getEndTime();
        if (Instant.now().isBefore(startTime)) {
            return ContestStatus.UPCOMING;
        } else if (Instant.now().isAfter(endTime)) {
            return ContestStatus.ENDED;
        }
        return ContestStatus.RUNNING;
    }
}
