package com.doanforces.modules.problem.specification;

import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.problem.entity.Tag;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProblemSpecification {

    public static Specification<Problem> containsTitle(String title) {
        return (root, query, criteriaBuilder) -> {
            String escaped = title.replace("%", "\\%").replace("_", "\\_");
            return criteriaBuilder.like(
                    criteriaBuilder.lower(root.get("title")),
                    "%" + escaped.toLowerCase() + "%");
        };
    }

    public static Specification<Problem> isPublic() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isFalse(root.get("isPrivate"));
    }

    public static Specification<Problem> hasTag(List<String> tags) {
        return (root, query, criteriaBuilder) -> {
            Join<Problem, Tag> problemTags = root.join("problemTags");

            return problemTags.get("name").in(tags);
        };
    }
}
