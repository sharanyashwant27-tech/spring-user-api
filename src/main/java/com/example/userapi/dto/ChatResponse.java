package com.example.userapi.dto;

import java.time.Instant;

public record ChatResponse(
        Long id,
        String prompt,
        String reply,
        Instant createdDate
) {
}
