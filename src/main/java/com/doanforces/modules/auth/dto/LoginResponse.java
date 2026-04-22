package com.doanforces.model.dto.user;

public record LoginResponse(String username, String accessToken, String refreshToken) {
}
