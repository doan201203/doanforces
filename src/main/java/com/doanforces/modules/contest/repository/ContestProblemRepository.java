package com.doanforces.modules.contest.repository;

import com.doanforces.modules.contest.dto.ProblemCountProjection;
import com.doanforces.modules.contest.entity.ContestProblem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContestProblemRepository extends JpaRepository<ContestProblem, String> {
    List<ContestProblem> findByContestIdOrderByDisplayIdAsc(String contestId);
    boolean existsByContestIdAndProblemId(String contestId, String problemId);
    boolean existsByContestIdAndDisplayId(String contestId, String displayId);

    Optional<ContestProblem> findByContestIdAndDisplayId(String contestId, String displayId);

    Optional<ContestProblem> findByContestIdAndProblemId(String contestId, String problemId);

    @Query("""
        select cp.contest.id as contestId, count(cp.id) as problemCount
        from ContestProblem cp
        where cp.contest.id in :contestIds
        group by cp.contest.id
        """)
    List<ProblemCountProjection> getProblemCount(List<String> contestIds);
}
