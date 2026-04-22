package com.doanforces.modules.user.repository;

import com.doanforces.modules.user.entity.Role;
import com.doanforces.common.enums.UserRoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, String> {
    Role findByRole(UserRoleEnum userRoleEnum);

}
