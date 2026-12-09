package com.thesis.fridge.auth.dtos;

import com.thesis.fridge.userProfile.ColorMode;
import com.thesis.fridge.userProfile.ColorTheme;
import com.thesis.fridge.userProfile.Language;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

public record RegisterRequest(String username,
                              @Email String email,
                              @Pattern(regexp = "^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[#?!@$%^&*-]).{8,}$",
                                      message = "Please enter a valid password") String password,
                              Language language,
                              ColorTheme colorTheme,
                              ColorMode colorMode) {
}
