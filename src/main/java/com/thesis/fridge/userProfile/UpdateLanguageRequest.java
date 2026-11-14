package com.thesis.fridge.userProfile;

import jakarta.validation.constraints.NotNull;

public record UpdateLanguageRequest(
        @NotNull(message = "Language is required")
        Language language
) {
}
