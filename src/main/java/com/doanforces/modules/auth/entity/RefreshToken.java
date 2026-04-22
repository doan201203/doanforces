package com.doanforces.modules.auth.entity;

import com.doanforces.common.BaseEntity;
import com.doanforces.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "refresh_tokens", indexes = {
        @Index(name = "idx_rf_token_createdAt", columnList = "created_at"),
        @Index(name = "idx_rf_token_userid", columnList = "user_id")
})
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter @Setter
public class RefreshToken extends BaseEntity {

    @Column(nullable = false)
    private String token;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE", nullable = false)
    private boolean revoked = false;
}
