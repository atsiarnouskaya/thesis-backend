package com.thesis.fridge.auth.service;

import com.thesis.fridge.auth.RoleEnum;
import com.thesis.fridge.auth.dtos.RegisterRequest;
import com.thesis.fridge.auth.entities.Role;
import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.auth.repository.RoleRepository;
import com.thesis.fridge.auth.repository.UserInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {
    private final UserInfoRepository repository;
    private final PasswordEncoder encoder;
    private final RoleRepository roleRepository;

    // Method to load user details by username (email)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> optionalUser = repository.findByEmail(username);

        if (optionalUser.isEmpty()) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }
        User user = optionalUser.get();
        return new UserInfoDetails(user);
    }

    public User requireByEmail(String email) {
        return repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
    }


    @Transactional
    public Boolean register(RegisterRequest registerRequest) {
        Optional<User> userOptional = repository.findByEmail(registerRequest.email());
        if (userOptional.isPresent()) {
            throw new IllegalArgumentException("Email already in use");
        }
        Role role = roleRepository.findByRole(RoleEnum.ROLE_USER).orElse(new Role(RoleEnum.ROLE_USER));
        User user = new User (registerRequest.username(), registerRequest.email(), encoder.encode(registerRequest.password()), role);
        applyPreferences(user, registerRequest);
        repository.save(user);
        return true;
    }

    private void applyPreferences(User user, RegisterRequest registerRequest) {
        if (registerRequest.language() != null) {
            user.setLanguage(registerRequest.language());
        }
        if (registerRequest.colorTheme() != null) {
            user.setColorTheme(registerRequest.colorTheme());
        }
        if (registerRequest.colorMode() != null) {
            user.setColorMode(registerRequest.colorMode());
        }
    }
}

