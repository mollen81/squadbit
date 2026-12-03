package com.squad.user.kafka.event;

import java.util.UUID;

public record UserEmailConfirmationEvent (
        String email,
        UUID userId
) {}