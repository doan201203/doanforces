package com.doanforces.model.entity;

import com.doanforces.model.enums.UserRoleEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter @Setter
public class Role extends BaseEntity {

    @Column(name = "role", nullable = false, unique = true)
    @Enumerated(EnumType.STRING)
    private UserRoleEnum role;

}
