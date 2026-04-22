package com.doanforces.modules.problem.entity;

import com.doanforces.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "test_cases")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Setter
@Getter
public class TestCase extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(name = "input_file", nullable = false)
    private String inputFile;

    @Column(name = "output_file", nullable = false)
    private String outputFile;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(name = "is_sample", columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Builder.Default
    private boolean isSample = false;

    @Builder.Default
    @Column(name = "score", nullable = false, columnDefinition = "double precision default 1.0")
    private Double score = 1.0;
}
