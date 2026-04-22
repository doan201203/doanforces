package com.doanforces.modules.contest.entity;

import com.doanforces.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "contest_standing_details")
@NoArgsConstructor
@AllArgsConstructor
@Setter @Getter
@Builder
public class ContestStandingDetail extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_standing_id", nullable = false)
    private ContestStanding contestStanding;

    @Column(name = "display_id", nullable = false)
    private String displayId;

    private Double score = 0.;

    @Column(name = "is_accepted", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isAccepted = false;

    @Column(name = "submission_count")
    private Integer submissionCount = 0;
}
