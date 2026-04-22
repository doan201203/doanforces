package com.doanforces.modules.contest.entity;

import com.doanforces.common.BaseEntity;
import com.doanforces.modules.problem.entity.Problem;
import com.doanforces.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.util.List;

@Entity
@Table(name = "contest_standings", indexes = {

})
@NoArgsConstructor
@AllArgsConstructor
@Getter @Setter
@Builder
public class ContestStanding extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @Builder.Default
    private Double score = 0.;

    @Builder.Default
    private Integer acceptedCount = 0;

    @OneToMany(mappedBy = "contestStanding", cascade = CascadeType.ALL)
    @BatchSize(size = 50)
    private List<ContestStandingDetail> contestStandingDetails;
}
