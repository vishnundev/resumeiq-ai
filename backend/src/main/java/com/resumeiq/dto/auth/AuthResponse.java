package com.resumeiq.dto.auth;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        UserInfo user
) {
    public record UserInfo(
            Long id,
            String fullName,
            String email,
            String role
    ) {}
}
