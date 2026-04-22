package com.doanforces.modules.auth.dto;

import com.doanforces.modules.user.dto.UserResponse;

public record LoginResponse(UserResponse user, String accessToken, String refreshToken) {
}
