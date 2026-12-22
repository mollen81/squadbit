package com.squad.user.kafka.consumer;

import com.squad.user.domain.dto.CreateUserDto;
import com.squad.user.kafka.dto.UserRegisteredEvent;
import com.squad.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceConsumer {
    private final UserService userService;

    @KafkaListener(topics = {"user.registered"}, groupId = "user-service-group")
    public void consumeUserRegisteredEvent(
            UserRegisteredEvent event,
            @Header(KafkaHeaders.PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        if(event == null || event.id() == null) {
            throw new IllegalArgumentException(
                    "Invalid UserRegisteredEvent at partition=%d offset=%d: event or id is null"
                            .formatted(partition, offset)
            );
        }

        log.info("Consuming message 'user.registered' for user: {}", event.id());
        userService.createUser(new CreateUserDto(
                event.id(),
                event.username(),
                event.steamId(),
                event.avatarUrl()
        ));
    }
}
