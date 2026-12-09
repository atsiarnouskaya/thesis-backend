package com.thesis.fridge.userProfile;

public record UserProfileResponseDto(String username, String email, byte[] profilePicture, Language language, ColorTheme colorTheme, ColorMode colorMode) {
}
