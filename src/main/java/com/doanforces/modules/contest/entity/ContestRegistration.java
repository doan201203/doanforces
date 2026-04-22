package com.doanforces.modules.contest.entity;

import com.doanforces.common.BaseEntity;
import com.doanforces.modules.user.entity.User;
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
@Table(name = "contest_registration", indexes = {
        @Index(name = "idx_contest_reg_created_at", columnList = "created_at"),
        @Index(name = "idx_contest_reg_contest_user", columnList = "contest_id, user_id")
}, uniqueConstraints = {
        @UniqueConstraint(name = "unique_contest_reg", columnNames = {"contest_id", "user_id"})
})
public class ContestRegistration extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id", nullable = false)
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "is_official")
    private boolean isOfficial = true; // true: Tham gia chính thức (tính điểm rank), false: Luyện tập (tự do)
}
