package com.doanforces.model.dto.user;

import com.doanforces.model.entity.Role;

import java.util.Set;

public record UserResponse(String id, String username, String userAvatar, String bio, Boolean activated, Set<Role> roles) {
}
