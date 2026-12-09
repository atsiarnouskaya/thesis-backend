package com.thesis.fridge.userProfile;

import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.auth.repository.UserInfoRepository;
import com.thesis.fridge.auth.service.JwtService;
import com.thesis.fridge.auth.service.UserInfoDetails;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.core.MinioService;
import com.thesis.fridge.core.SecurityUtils;
import io.minio.errors.ErrorResponseException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProfileService {
    private final UserInfoRepository userInfoRepository;
    private final MinioService minioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final SecurityUtils securityUtils;

    @Value("${spring.application.s3_user_bucket_name}")
    private String bucketName;

    public UserProfileResponseDto getCurrentUser(UserInfoDetails user) throws ErrorResponseException {
        byte[] profilePicture = user.getProfilePicture() != null ? minioService.obtainFile(user.getProfilePicture(), bucketName) : null;
        return new UserProfileResponseDto(user.getDisplayName(), user.getEmail(), profilePicture, user.getLanguage(), user.getColorTheme(), user.getColorMode());
    }

    public void setProfilePicture(String originalFilename, byte[] bytes, String bucketName, UserInfoDetails user) {
        minioService.uploadFile(originalFilename, bytes, bucketName);
        User userEntity = userInfoRepository.findByEmail(user.getEmail()).orElseThrow();
        userEntity.setProfilePictureName(originalFilename);
        userInfoRepository.save(userEntity);
    }

    public AuthTokenResponse updateUsername(UserInfoDetails principal, UpdateUsernameRequest request) {
        User user = requireUserEntity(principal);
        String trimmed = request.username().trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Username is required");
        }

        user.setUsername(trimmed);
        userInfoRepository.save(user);
        return new AuthTokenResponse(jwtService.generateToken(user));
    }

    public AuthTokenResponse updateEmail(UserInfoDetails principal, UpdateEmailRequest request) {
        User user = requireUserEntity(principal);
        assertCurrentPassword(user, request.currentPassword());

        String normalizedEmail = request.email().trim();
        if (userInfoRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, user.getId())) {
            throw new IllegalArgumentException("Email already in use");
        }

        user.setEmail(normalizedEmail);
        userInfoRepository.save(user);
        return new AuthTokenResponse(jwtService.generateToken(user));
    }

    public AuthTokenResponse updatePassword(UserInfoDetails principal, UpdatePasswordRequest request) {
        User user = requireUserEntity(principal);
        assertCurrentPassword(user, request.currentPassword());

        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must differ from the current password");
        }

        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userInfoRepository.save(user);
        return new AuthTokenResponse(jwtService.generateToken(user));
    }

    public void updateLanguage(UserInfoDetails principal, UpdateLanguageRequest request) {
        User user = requireUserEntity(principal);
        user.setLanguage(request.language());
        userInfoRepository.save(user);
    }

    public void updateColorMode(UserInfoDetails principal, UpdateColorModeRequest request) {
        User user = requireUserEntity(principal);
        user.setColorMode(request.colorMode());
        userInfoRepository.save(user);
    }

    public void updateColorTheme(UserInfoDetails principal, UpdateColorThemeRequest request) {
        User user = requireUserEntity(principal);
        user.setColorTheme(request.colorTheme());
        userInfoRepository.save(user);
    }

    @Transactional
    public void deleteAccount(UserInfoDetails principal, DeleteAccountRequest request) {
        User user = requireUserEntity(principal);
        assertCurrentPassword(user, request.currentPassword());

        if (user.getProfilePictureName() != null && !user.getProfilePictureName().isBlank()) {
            minioService.deleteFile(user.getProfilePictureName(), bucketName);
        }

        userInfoRepository.delete(user);
    }

    private User requireUserEntity(UserInfoDetails principal) {
        return userInfoRepository.findByEmail(principal.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private void assertCurrentPassword(User user, String rawPassword) {
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid current password");
        }
    }

    public Language getCurrentUserLanguage() {
        UUID userId = securityUtils.getCurrentUserId();
        User user = userInfoRepository.findById(userId).orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));
        return user.getLanguage();
    }
}
