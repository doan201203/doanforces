package com.doanforces.modules.contest.entity;

import com.doanforces.common.BaseEntity;
import com.doanforces.modules.problem.entity.Problem;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "contest_problem", indexes = {
        @Index(name = "idx_contest_prob_created_at", columnList = "created_at"),
        @Index(name = "idx_contest_prob_contest_prob", columnList = "contest_id, problem_id"),
        @Index(name = "idx_contest_prob_contest_display", columnList = "contest_id, display_id")
})
public class ContestProblem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id", nullable = false)
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(name = "display_id", nullable = false, length = 10)
    private String displayId; // e.g: A, B, C, D1, D2

    @Column(name = "score_weight", nullable = false)
    private int scoreWeight = 1; // Default score weight
}
