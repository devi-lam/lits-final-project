package com.tradingapp.auth.dto;

import com.tradingapp.auth.User;

public record UserResponse(Long id, String email, String fullName) {
    public static UserResponse from(User u) {
        return new UserResponse(u.id, u.email, u.fullName);
    }
}