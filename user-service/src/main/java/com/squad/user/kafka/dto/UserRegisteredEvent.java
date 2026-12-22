package com.squad.user.kafka.dto;

import java.util.UUID;

public record UserRegisteredEvent(
        UUID id,
        String username,
        String steamId,
        String avatarUrl
) {}