package com.doanforces.mapper;

import com.doanforces.modules.auth.dto.RegisterRequest;
import com.doanforces.modules.user.dto.UserResponse;
import com.doanforces.modules.user.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
    User toUser(RegisterRequest request);
}
