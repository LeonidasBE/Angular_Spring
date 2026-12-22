package com.leonidas.HelpDesk.api.dto;

import com.leonidas.HelpDesk.api.entity.User;
import com.leonidas.HelpDesk.api.enums.ProfileEnum;

public record UserResponse(String id, String email, ProfileEnum profile) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getProfile());
    }
}
