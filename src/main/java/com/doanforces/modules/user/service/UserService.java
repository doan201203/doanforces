package com.doanforces.modules.user.service;

import com.doanforces.common.enums.UserErrorCode;
import com.doanforces.common.exception.BusinessException;
import com.doanforces.common.util.CustomUserDetails;
import com.doanforces.modules.user.mapper.UserMapper;
import com.doanforces.modules.user.dto.UserResponse;
import com.doanforces.modules.user.dto.UserUpdateRequest;
import com.doanforces.modules.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j(topic = "USER-SERVICE")
public class UserService {

    private final UserMapper userMapper;
    private final UserRepository userRepository;

    public UserService(UserMapper userMapper, UserRepository userRepository) {
        this.userMapper = userMapper;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(CustomUserDetails user) {

        return userMapper.toResponse(userRepository.findById(user.getId())
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND)));
    }

    @Transactional
    public UserResponse updateUser(CustomUserDetails user, UserUpdateRequest request) {

        var usr = userRepository.findById(user.getId())
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
        userMapper.updateUser(usr, request);

        return userMapper.toResponse(userRepository.save(usr));
    }

}
