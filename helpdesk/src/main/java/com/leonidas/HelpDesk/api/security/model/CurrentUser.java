package com.leonidas.HelpDesk.api.security.model;

import com.leonidas.HelpDesk.api.dto.UserResponse;

public record CurrentUser(String token, UserResponse user) {
}
