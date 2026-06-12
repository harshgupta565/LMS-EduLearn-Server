package com.edulearn.auth.dto;

import com.edulearn.auth.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserProfileResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String provider;
    private Long mobile;
    private String bio;
    private String profilePicUrl;
    private LocalDateTime createdAt;

    public static UserProfileResponse from(User user) {
        UserProfileResponse dto = new UserProfileResponse();
        dto.setUserId(user.getUserId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());
        dto.setProvider(user.getProvider());
        dto.setMobile(user.getMobile());
        dto.setBio(user.getBio());
        dto.setProfilePicUrl(user.getProfilePicUrl());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
}
