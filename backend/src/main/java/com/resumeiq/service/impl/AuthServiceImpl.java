package com.resumeiq.service.impl;

import com.resumeiq.dto.auth.AuthResponse;
import com.resumeiq.dto.auth.ForgotPasswordRequest;
import com.resumeiq.dto.auth.LoginRequest;
import com.resumeiq.dto.auth.RefreshTokenRequest;
import com.resumeiq.dto.auth.RegisterRequest;
import com.resumeiq.dto.auth.ResetPasswordRequest;
import com.resumeiq.dto.auth.UpdateProfileRequest;
import com.resumeiq.dto.auth.UserProfileResponse;
import com.resumeiq.entity.PasswordResetToken;
import com.resumeiq.entity.RefreshToken;
import com.resumeiq.entity.Role;
import com.resumeiq.entity.User;
import com.resumeiq.exception.BadRequestException;
import com.resumeiq.exception.DuplicateResourceException;
import com.resumeiq.exception.ResourceNotFoundException;
import com.resumeiq.mapper.UserMapper;
import com.resumeiq.repository.PasswordResetTokenRepository;
import com.resumeiq.repository.RefreshTokenRepository;
import com.resumeiq.repository.UserRepository;
import com.resumeiq.security.JwtTokenProvider;
import com.resumeiq.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserMapper userMapper;

    public AuthServiceImpl(UserRepository userRepository,
                           RefreshTokenRepository refreshTokenRepository,
                           PasswordResetTokenRepository passwordResetTokenRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtTokenProvider jwtTokenProvider,
                           UserMapper userMapper) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email().toLowerCase().trim())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .enabled(true)
                .build();

        user = userRepository.save(user);
        log.info("User registered: {}", user.getEmail());

        String accessToken = jwtTokenProvider.generateAccessToken(user.getEmail());
        String refreshTokenValue = createRefreshToken(user);

        return new AuthResponse(
                accessToken,
                refreshTokenValue,
                "Bearer",
                userMapper.toUserInfo(user)
        );
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", request.email()));

        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshTokenValue = createRefreshToken(user);

        log.info("User logged in: {}", user.getEmail());

        return new AuthResponse(
                accessToken,
                refreshTokenValue,
                "Bearer",
                userMapper.toUserInfo(user)
        );
    }

    @Override
    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndRevokedFalse(request.refreshToken())
                .orElseThrow(() -> new BadRequestException("Invalid or revoked refresh token"));

        if (refreshToken.getExpiry().isBefore(LocalDateTime.now())) {
            refreshToken.setRevoked(true);
            refreshTokenRepository.save(refreshToken);
            throw new BadRequestException("Refresh token has expired. Please login again.");
        }

        // Revoke old refresh token (rotation)
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        User user = refreshToken.getUser();
        String newAccessToken = jwtTokenProvider.generateAccessToken(user.getEmail());
        String newRefreshTokenValue = createRefreshToken(user);

        log.info("Token refreshed for user: {}", user.getEmail());

        return new AuthResponse(
                newAccessToken,
                newRefreshTokenValue,
                "Bearer",
                userMapper.toUserInfo(user)
        );
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenAndRevokedFalse(request.refreshToken())
                .orElseThrow(() -> new BadRequestException("Invalid or already revoked refresh token"));

        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        log.info("User logged out, refresh token revoked");
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.email()).orElse(null);

        // Always return success to prevent email enumeration
        if (user == null) {
            log.warn("Forgot password requested for non-existent email: {}", request.email());
            return;
        }

        // Delete existing tokens for this user
        passwordResetTokenRepository.deleteAllByUserId(user.getId());

        // Generate new reset token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .user(user)
                .token(token)
                .expiry(LocalDateTime.now().plusHours(1))
                .used(false)
                .build();

        passwordResetTokenRepository.save(resetToken);

        // Log the token (actual email sending not implemented)
        log.info("=== PASSWORD RESET TOKEN ===");
        log.info("Email: {}", user.getEmail());
        log.info("Token: {}", token);
        log.info("Expiry: {}", resetToken.getExpiry());
        log.info("Reset URL: http://localhost:5173/reset-password?token={}", token);
        log.info("============================");
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new BadRequestException("Passwords do not match");
        }

        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenAndUsedFalse(request.token())
                .orElseThrow(() -> new BadRequestException("Invalid or already used reset token"));

        if (resetToken.getExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Reset token has expired. Please request a new one.");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        // Revoke all refresh tokens for security
        refreshTokenRepository.revokeAllByUserId(user.getId());

        log.info("Password reset for user: {}", user.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));

        // Check if new email is already taken by another user
        if (!user.getEmail().equalsIgnoreCase(request.email())
                && userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        user.setFullName(request.fullName());
        user.setEmail(request.email().toLowerCase().trim());
        user = userRepository.save(user);

        log.info("Profile updated for user: {}", user.getEmail());
        return userMapper.toProfileResponse(user);
    }

    private String createRefreshToken(User user) {
        String tokenValue = jwtTokenProvider.generateRefreshTokenValue();
        long expirationMs = jwtTokenProvider.getRefreshTokenExpirationMs();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(tokenValue)
                .expiry(LocalDateTime.now().plusSeconds(expirationMs / 1000))
                .revoked(false)
                .build();

        refreshTokenRepository.save(refreshToken);
        return tokenValue;
    }
}
