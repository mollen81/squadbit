package com.squad.user.domain.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserDto(
        UUID id,
        String username,
        String steamId,
        String avatarUrl,
        OffsetDateTime createdAt,
        OffsetDateTime lastLoginAt
) {}