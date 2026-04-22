package com.doanforces.util;

import com.doanforces.model.entity.Role;
import com.doanforces.model.enums.UserRoleEnum;
import com.doanforces.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {

        if (roleRepository.count() < 2) {

            roleRepository.save(new Role(UserRoleEnum.USER));
            roleRepository.save(new Role(UserRoleEnum.ADMIN));
            roleRepository.save(new Role(UserRoleEnum.BAN));

        }
    }
}
