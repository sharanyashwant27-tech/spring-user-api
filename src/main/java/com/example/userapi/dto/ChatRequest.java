package com.example.userapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank(message = "Prompt is required")
        @Size(max = 4000, message = "Prompt must be at most 4000 characters")
        String prompt
) {
}
