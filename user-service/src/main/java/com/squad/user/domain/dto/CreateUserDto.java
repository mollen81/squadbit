package com.squad.user.domain.dto;

import java.util.UUID;

public record CreateUserDto(
        UUID id,
        String username,
        String steamId,
        String avatarUrl
) {}