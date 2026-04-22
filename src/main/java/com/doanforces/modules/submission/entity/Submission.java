package com.doanforces.modules.submission.entity;

import com.doanforces.common.BaseEntity;
import com.doanforces.common.enums.Language;
import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "submissions")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Submission extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Language language;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String sourceCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SubmissionStatus status = SubmissionStatus.PENDING;

    @Column(name = "time_passed")
    private Long timePassed;

    @Column(name = "memory_passed")
    private Long memoryPassed;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    private Double score = 0.;
}
