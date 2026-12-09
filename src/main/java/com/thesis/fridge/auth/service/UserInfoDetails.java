package com.thesis.fridge.auth.service;

import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.userProfile.ColorMode;
import com.thesis.fridge.userProfile.ColorTheme;
import com.thesis.fridge.userProfile.Language;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public class UserInfoDetails implements UserDetails {
    @Getter
    private final UUID id;
    private final String loginEmail;
    @Getter
    private final String displayName;
    @Getter
    private final String email;
    private final String password;
    private final List<SimpleGrantedAuthority> authorities;
    @Getter
    private final String profilePicture;
    @Getter
    private final Language language;
    @Getter
    private final ColorTheme colorTheme;
    @Getter
    private final ColorMode colorMode;

    public UserInfoDetails(User user) {
        this.id = user.getId();
        this.loginEmail = user.getEmail();
        this.displayName = user.getUsername();
        this.password = user.getPassword();
        this.email = user.getEmail();
        this.authorities = Stream.of(user.getRole().getRole().name())
                .map(SimpleGrantedAuthority::new)
                .toList();
        this.profilePicture = user.getProfilePictureName();
        this.language = user.getLanguage();
        this.colorTheme = user.getColorTheme();
        this.colorMode = user.getColorMode();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return loginEmail;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
