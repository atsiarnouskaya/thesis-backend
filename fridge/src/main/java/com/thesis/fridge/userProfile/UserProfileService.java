package com.thesis.fridge.userProfile;

import com.thesis.fridge.auth.repository.UserInfoRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserProfileService {
    private final UserInfoRepository userInfoRepository;
}
