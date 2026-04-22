package com.doanforces.modules.contest.repository;

import com.doanforces.modules.contest.dto.ContestStandingResponse;
import com.doanforces.modules.contest.entity.ContestStanding;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ContestStandingRepository extends JpaRepository<ContestStanding, String> {
    Optional<ContestStanding> findByContestIdAndUserId(String s, String s1);

    Page<ContestStanding> findByContestIdOrderByScoreDescAcceptedCountDesc(String id, Pageable pageable);
}
