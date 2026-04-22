package com.doanforces.modules.contest.repository;

import com.doanforces.modules.contest.entity.Contest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContestRepository extends JpaRepository<Contest, String> {
    Page<Contest> findByIsPrivate(boolean isPrivate, Pageable pageable);
}
