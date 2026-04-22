package com.doanforces.modules.contest.repository;

import com.doanforces.modules.contest.entity.ContestStanding;
import com.doanforces.modules.contest.entity.ContestStandingDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContestStandingDetailRepository extends JpaRepository<ContestStandingDetail, String> {
    Optional<ContestStandingDetail> findByContestStandingAndDisplayId(ContestStanding contestStanding, String displayId);
}
