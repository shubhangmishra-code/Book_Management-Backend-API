package com.bookstore.dto;

public record AuthResponse(
    String token,
    String type,
    Long expiresIn,
    String username,
    String email
) {}
