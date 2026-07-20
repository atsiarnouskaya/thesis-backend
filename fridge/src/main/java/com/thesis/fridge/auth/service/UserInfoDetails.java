package com.thesis.fridge.auth.service;

import com.thesis.fridge.auth.entities.User;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

public class UserInfoDetails implements UserDetails {

    private final String username;
    private final String email;
    private final String password;
    private final List<SimpleGrantedAuthority> authorities;

    public UserInfoDetails(User user) {
        this.username = user.getEmail(); // Use email as username
        this.password = user.getPassword();
        this.email = user.getEmail();
        this.authorities = Stream.of(user.getRole().getRole().name())
                .map(SimpleGrantedAuthority::new)
                .toList();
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
        return username;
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
