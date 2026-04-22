package com.doanforces.modules.contest.repository;

import com.doanforces.modules.contest.dto.ParticipantCountProjection;
import com.doanforces.modules.contest.entity.ContestRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ContestRegistrationRepository extends JpaRepository<ContestRegistration, String> {
    Optional<ContestRegistration> findByContestIdAndUserId(String contestId, String userId);
    boolean existsByContestIdAndUserId(String contestId, String userId);
    List<ContestRegistration> findByUserIdOrderByCreatedAtDesc(String userId);

    @Query("""
        select cr.contest.id as contestId, count(cr.id) as participantCount
        from ContestRegistration cr
        where cr.contest.id in :contestIds
        group by cr.contest.id
        """)
    List<ParticipantCountProjection> getParticipants(List<String> contestIds);
}
