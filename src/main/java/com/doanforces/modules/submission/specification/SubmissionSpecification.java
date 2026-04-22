package com.doanforces.modules.submission.specification;

import com.doanforces.common.enums.Language;
import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.modules.submission.entity.Submission;
import org.springframework.data.jpa.domain.Specification;

public class SubmissionSpecification {

    public static Specification<Submission> hasUserId(String userId) {
        return (root, query, criteriaBuilder) -> userId == null ? null
                : criteriaBuilder.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Submission> hasProblemId(String problemId) {
        return (root, query, criteriaBuilder) -> problemId == null ? null
                : criteriaBuilder.equal(root.get("problem").get("id"), problemId);
    }

    public static Specification<Submission> hasLanguage(Language language) {
        return (root, qr, cb) -> cb.equal(root.get("language"), language);
    }

    public static Specification<Submission> hasStatus(SubmissionStatus status) {
        return (root, qr, cb) -> cb.equal(root.get("status"), status);
    }
}
