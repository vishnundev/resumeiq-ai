package com.resumeiq.service;

import com.resumeiq.dto.auth.AuthResponse;
import com.resumeiq.dto.auth.ForgotPasswordRequest;
import com.resumeiq.dto.auth.LoginRequest;
import com.resumeiq.dto.auth.RefreshTokenRequest;
import com.resumeiq.dto.auth.RegisterRequest;
import com.resumeiq.dto.auth.ResetPasswordRequest;
import com.resumeiq.dto.auth.UpdateProfileRequest;
import com.resumeiq.dto.auth.UserProfileResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    void logout(RefreshTokenRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    UserProfileResponse getProfile(String email);

    UserProfileResponse updateProfile(String email, UpdateProfileRequest request);
}
