package com.doanforces.modules.problem.repository;

import com.doanforces.common.enums.ProblemTagEnum;
import com.doanforces.modules.problem.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tag, String> {

    Optional<Tag> findByName(ProblemTagEnum name);
}
