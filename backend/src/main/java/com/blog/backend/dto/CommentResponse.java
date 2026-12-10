package com.blog.backend.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        String text,
        String authorName,
        LocalDateTime createdAt
) {}