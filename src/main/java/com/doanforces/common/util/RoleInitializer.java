package com.doanforces.common.util;

import com.doanforces.common.enums.ProblemTagEnum;
import com.doanforces.modules.auth.entity.UserCredential;
import com.doanforces.modules.auth.repository.UserCredentialRepository;
import com.doanforces.modules.problem.entity.Tag;
import com.doanforces.modules.problem.repository.TagRepository;
import com.doanforces.modules.user.entity.Role;
import com.doanforces.common.enums.UserRoleEnum;
import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.user.repository.RoleRepository;
import com.doanforces.modules.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j(topic = "ROLE-INITIALIZER")
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserCredentialRepository userCredentialRepository;
    private final TagRepository tagRepository;

    @Value("${app.seed.default-admin.enabled:false}")
    private boolean defaultAdminEnabled;

    @Value("${app.seed.default-admin.email:}")
    private String defaultAdminEmail;

    @Value("${app.seed.default-admin.password:}")
    private String defaultAdminPassword;

    @Override
    public void run(String... args) {

        if (roleRepository.findByRole(UserRoleEnum.USER) == null) {
            roleRepository.save(new Role(UserRoleEnum.USER));
        }
        if (roleRepository.findByRole(UserRoleEnum.ADMIN) == null) {
            roleRepository.save(new Role(UserRoleEnum.ADMIN));
        }
        if (roleRepository.findByRole(UserRoleEnum.BAN) == null) {
            roleRepository.save(new Role(UserRoleEnum.BAN));
        }

        Role adminRole = roleRepository.findByRole(UserRoleEnum.ADMIN);
        if (defaultAdminEnabled) {
            seedDefaultAdmin(adminRole);
        }

        for (ProblemTagEnum tagEnum : ProblemTagEnum.values()) {
            if (tagRepository.findByName(tagEnum).isEmpty()) {
                var tag = Tag.builder()
                        .name(tagEnum)
                        .description("")
                        .build();
                tagRepository.save(tag);
            }
        }
    }

    private void seedDefaultAdmin(Role adminRole) {
        if (!StringUtils.hasText(defaultAdminEmail) || !StringUtils.hasText(defaultAdminPassword)) {
            log.warn("Skip default admin seed because APP_SEED_DEFAULT_ADMIN_EMAIL/PASSWORD is missing");
            return;
        }

        var userOptional = userRepository.findByEmail(defaultAdminEmail);
        String username = defaultAdminEmail.contains("@")
            ? defaultAdminEmail.substring(0, defaultAdminEmail.indexOf("@"))
            : defaultAdminEmail;
        User user = userOptional.orElseGet(() -> User.builder()
            .username(username)
                .email(defaultAdminEmail)
                .bio("admin")
                .activated(true)
                .roles(Set.of(adminRole))
                .build());

        user.setActivated(true);
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.setRoles(Set.of(adminRole));
        }

        userRepository.save(user);

        if (userCredentialRepository.findByUser(user).isEmpty()) {
            var credential = UserCredential.builder()
                    .user(user)
                    .passwordHash(passwordEncoder.encode(defaultAdminPassword))
                    .build();
            userCredentialRepository.save(credential);
        }
    }
}
