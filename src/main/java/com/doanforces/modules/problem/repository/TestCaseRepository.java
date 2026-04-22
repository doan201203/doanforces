package com.doanforces.modules.problem.repository;

import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestCaseRepository extends JpaRepository<TestCase, String> {

    List<TestCase> findByProblemIdOrderByOrderIndex(String problemId);

    void deleteAllByProblemId(String problemId);

    void deleteAllByProblem(Problem problem);
}
