package com.thesis.fridge.userProfile;

import jakarta.validation.constraints.NotNull;

public record UpdateColorModeRequest(
        @NotNull(message = "Color mode is required")
        ColorMode colorMode
) {
}
