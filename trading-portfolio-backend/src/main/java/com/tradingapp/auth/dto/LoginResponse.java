package com.tradingapp.auth.dto;

public record LoginResponse(String token, UserResponse user) {}