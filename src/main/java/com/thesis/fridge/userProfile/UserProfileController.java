package com.thesis.fridge.userProfile;

import com.thesis.fridge.auth.service.UserInfoDetails;
import com.thesis.fridge.core.MinioService;
import io.minio.errors.ErrorResponseException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
public class UserProfileController {
    private final MinioService minioService;
    private final UserProfileService userProfileService;

    @Value("${spring.application.s3_user_bucket_name}")
    private String bucketName;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponseDto> getCurrentUser(@AuthenticationPrincipal UserInfoDetails user) throws ErrorResponseException {
        return ResponseEntity.ok(userProfileService.getCurrentUser(user));
    }

    @PostMapping(value = "/uploadProfilePicture")
    public ResponseEntity<Void> uploadProfilePicture(@RequestParam("file") MultipartFile file, @AuthenticationPrincipal UserInfoDetails user) throws IOException {
        userProfileService.setProfilePicture(file.getOriginalFilename(), file.getBytes(), bucketName, user);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/me/username")
    public ResponseEntity<AuthTokenResponse> updateUsername(
            @AuthenticationPrincipal UserInfoDetails user,
            @Valid @RequestBody UpdateUsernameRequest request
    ) {
        return ResponseEntity.ok(userProfileService.updateUsername(user, request));
    }

    @PatchMapping("/me/email")
    public ResponseEntity<AuthTokenResponse> updateEmail(
            @AuthenticationPrincipal UserInfoDetails user,
            @Valid @RequestBody UpdateEmailRequest request
    ) {
        return ResponseEntity.ok(userProfileService.updateEmail(user, request));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<AuthTokenResponse> updatePassword(
            @AuthenticationPrincipal UserInfoDetails user,
            @Valid @RequestBody UpdatePasswordRequest request
    ) {
        return ResponseEntity.ok(userProfileService.updatePassword(user, request));
    }

    @PatchMapping("/me/language")
    public ResponseEntity<Void> updateLanguage(
            @AuthenticationPrincipal UserInfoDetails user,
            @Valid @RequestBody UpdateLanguageRequest request
    ) {
        userProfileService.updateLanguage(user, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/me/color-mode")
    public ResponseEntity<Void> updateColorMode(
            @AuthenticationPrincipal UserInfoDetails user,
            @Valid @RequestBody UpdateColorModeRequest request
    ) {
        userProfileService.updateColorMode(user, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/me/color-theme")
    public ResponseEntity<Void> updateColorTheme(
            @AuthenticationPrincipal UserInfoDetails user,
            @Valid @RequestBody UpdateColorThemeRequest request
    ) {
        userProfileService.updateColorTheme(user, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteAccount(
            @AuthenticationPrincipal UserInfoDetails user,
            @Valid @RequestBody DeleteAccountRequest request
    ) {
        userProfileService.deleteAccount(user, request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
