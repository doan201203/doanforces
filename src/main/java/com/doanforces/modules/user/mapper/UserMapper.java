package com.doanforces.modules.user.mapper;

import com.doanforces.modules.auth.dto.RegisterRequest;
import com.doanforces.modules.user.dto.UserResponse;
import com.doanforces.modules.user.dto.UserUpdateRequest;
import com.doanforces.modules.user.entity.User;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
    User toUser(RegisterRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}
