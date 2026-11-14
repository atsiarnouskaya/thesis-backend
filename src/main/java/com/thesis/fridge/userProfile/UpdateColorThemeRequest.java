package com.thesis.fridge.userProfile;

import jakarta.validation.constraints.NotNull;

public record UpdateColorThemeRequest(
        @NotNull(message = "Color theme is required")
        ColorTheme colorTheme
) {
}
