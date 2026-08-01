package com.thesis.fridge.userProfile;

import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.auth.service.UserInfoDetails;
import com.thesis.fridge.core.MinioService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@AllArgsConstructor
public class UserProfileController {
    private final MinioService minioService;
    private final UserProfileService userProfileService;

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserInfoDetails user) {
        return ResponseEntity.ok(user.getUsername());
    }

    @PostMapping(value = "/uploadProfilePicture", produces = "image/jpeg")
    public ResponseEntity<?> uploadProfilePicture(@RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity
                .ok(minioService.uploadFile(file.getOriginalFilename(), file.getBytes(), "user-related-pictures"));
    }
}
