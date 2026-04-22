package com.doanforces.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_credentials", indexes = {
    @Index(name = "idx_user_credential_created_at", columnList = "created_at"),
})
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter @Setter
public class UserCredential extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "password_hash")
    private String passwordHash;
}
