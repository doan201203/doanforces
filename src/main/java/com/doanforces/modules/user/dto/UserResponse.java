package com.doanforces.modules.user.dto;

import com.doanforces.modules.user.entity.Role;

import java.util.Set;

public record UserResponse(String id, String username, String userAvatar, String bio, Boolean activated, Set<Role> roles) {
}
