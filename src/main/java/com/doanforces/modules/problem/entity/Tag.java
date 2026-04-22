package com.doanforces.modules.problem.entity;

import com.doanforces.common.BaseEntity;
import com.doanforces.common.enums.ProblemTagEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tags")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter @Setter
public class Tag extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private ProblemTagEnum name;
    private String description;

}
