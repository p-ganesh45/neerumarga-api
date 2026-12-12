package com.neerumarga.neerumarga_api.dto;

import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String role,
        LocalDateTime createdAt
) {
}
