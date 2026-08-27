package com.thesis.fridge.userProfile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUsernameRequest(
        @NotBlank(message = "Username is required")
        @Size(max = 255, message = "Username is too long")
        String username
) {
}
