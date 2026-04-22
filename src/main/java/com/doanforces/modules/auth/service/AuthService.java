package com.doanforces.modules.user.service;

import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.enums.ErrorCode;
import com.doanforces.mapper.UserMapper;
import com.doanforces.modules.auth.dto.LoginRequest;
import com.doanforces.modules.auth.dto.LoginResponse;
import com.doanforces.modules.auth.dto.RegisterRequest;
import com.doanforces.modules.user.dto.UserResponse;
import com.doanforces.modules.user.entity.Role;
import com.doanforces.modules.user.entity.User;
import com.doanforces.modules.auth.entity.UserCredential;
import com.doanforces.common.enums.UserRoleEnum;
import com.doanforces.modules.user.repository.RoleRepository;
import com.doanforces.modules.auth.repository.UserCredentialRepository;
import com.doanforces.modules.user.repository.UserRepository;
import com.doanforces.modules.auth.service.JWTService;
import com.doanforces.modules.auth.service.OTPService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j(topic = "USER-SERVICE")
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OTPService oTPService;
    private final RoleRepository roleRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final JWTService jWTService;

    @Transactional
    public UserResponse register(RegisterRequest request) {

        if (!Objects.equals(request.getPassword(), request.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.CONFIRM_PASSWORD_NOT_MATCH);
        }

        Optional<User> user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getEmail());
        if (user.isPresent()) {
            if (!user.get().getActivated()) {
                oTPService.createAndSendOTP(user.get());
                return userMapper.toResponse(user.get());
            } else
                throw new BusinessException(ErrorCode.USER_EXISTED);
        }

        Role role = roleRepository.findByRole(UserRoleEnum.USER);

        User newUser = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .activated(false)
                .roles(Set.of(role))
                .build();
        userRepository.save(newUser);

        var credential = UserCredential.builder()
                .user(newUser)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .build();
        userCredentialRepository.save(credential);

        oTPService.createAndSendOTP(newUser);
        return userMapper.toResponse(newUser);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!user.getActivated()) throw new BusinessException(ErrorCode.USER_INACTIVATED);

        var credential = userCredentialRepository.findByUser(user)
                .orElseThrow(() -> new BusinessException(ErrorCode.CREDENTIAL_NOT_FOUND));

        if (!passwordEncoder.matches(request.getPassword(), credential.getPasswordHash()))
            throw new BusinessException(ErrorCode.PASSWORD_INVALID);

        return new LoginResponse(user.getUsername(), jWTService.generateToken(user), "abc");
    }
}
