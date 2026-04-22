package com.doanforces.repository;

import com.doanforces.model.entity.Role;
import com.doanforces.model.enums.UserRoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, String> {
    Role findByRole(UserRoleEnum userRoleEnum);
}
