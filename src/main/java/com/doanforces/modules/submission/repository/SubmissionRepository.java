package com.doanforces.modules.submission.repository;

import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.modules.problem.dto.ProblemStatusProjection;
import com.doanforces.modules.submission.dto.ProblemAcceptedRateProjection;
import com.doanforces.modules.submission.entity.Submission;

import java.util.List;

import com.doanforces.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, String>, JpaSpecificationExecutor<Submission> {
    @Query("""
            SELECT s.problem.id AS problemId,
            CASE
                WHEN SUM(CASE WHEN s.status = :status THEN 1 ELSE 0 END) > 0 THEN 'ACCEPTED'
                WHEN COUNT(s.id) > 0 THEN 'ATTEMPTED'
                ELSE 'NOT_SUBMITTED'
            END AS statusText
            FROM Submission s
            WHERE s.user.id = :userId
            AND s.problem.id IN :problemIds
            GROUP BY s.problem.id
            """)
    List<ProblemStatusProjection> getStatusByUserIdAndProblemIds(String userId, List<String> problemIds, SubmissionStatus status);

    @Query("""
        SELECT s.problem.id as problemId,
                sum(CASE WHEN s.status = :status THEN 1 ELSE 0 END) as acceptedCount ,
                count(s.id) as totalCount
        FROM Submission as s
        WHERE s.problem.id IN :problemIds
        AND (:userId IS NULL or s.user.id = :userId)
        group by s.problem.id
        """)
    List<ProblemAcceptedRateProjection> getAcceptedRate(List<String> problemIds, SubmissionStatus status, String userId);

    String user(User user);
}
