package com.skillbridge.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        UserSummaryDto user
) {}
