package com.blog.backend.dto;

// What the server sends back after register or login
public record AuthResponse(
        String token,
        String name,
        String email,
        String role
) {}