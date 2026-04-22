package com.doanforces.modules.problem.entity;

import com.doanforces.common.BaseEntity;

import com.doanforces.modules.submission.entity.Submission;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "problems")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Problem extends BaseEntity {

    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    private Long difficulty;

    @Column(name = "input_description", columnDefinition = "TEXT")
    private String inputDescription;

    @Column(name = "output_description", columnDefinition = "TEXT")
    private String outputDescription;

    @Column(name = "time_limit")
    private Long timeLimit;

    @Column(name = "memory_limit")
    private Long memoryLimit;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "problem_tags",
            joinColumns = @JoinColumn(name = "problem_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> problemTags = new HashSet<>();

    @Column(name = "test_case_path", nullable = true)
    private String testCasePath;

    @Builder.Default
    @Column(name = "is_private", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isPrivate = false;

    @Builder.Default
    @OneToMany(mappedBy = "problem", orphanRemoval = true, cascade = CascadeType.ALL)
    private List<TestCase> testCases = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Submission> submissions = new ArrayList<>();
}
