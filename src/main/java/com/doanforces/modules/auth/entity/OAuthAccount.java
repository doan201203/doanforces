package com.doanforces.modules.auth.entity;

import com.doanforces.common.BaseEntity;
import com.doanforces.modules.user.entity.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "oauth_accounts")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter @Setter
public class OAuthAccount extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String provider;

    @Column(name = "provider_user_id")
    private String providerUserId;
}
