package com.blog.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PostRequest(
        @NotBlank String title,
        @NotBlank String content,
        @NotNull Long authorId   // TEMPORARY: replaced by the logged-in user in Phase 4
) {}