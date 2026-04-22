package com.doanforces.modules.problem.repository;

import com.doanforces.modules.problem.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ProblemRepository extends JpaSpecificationExecutor<Problem>, JpaRepository<Problem, String> {

}
