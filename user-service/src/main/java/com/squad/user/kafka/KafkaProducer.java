package com.squad.user.kafka;

import com.squad.user.kafka.event.UserEmailConfirmationEvent;
import com.squad.user.kafka.event.UserRegisteredEvent;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Builder
@Service
@RequiredArgsConstructor
public class KafkaProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC_USER_REGISTERED = "user.registered";
    private static final String TOPIC_USER_MAIL_CONFIRMATION = "user.mail.confirmation";

    public void sendUserRegisteredEvent(UserRegisteredEvent event) {
        log.info("Sending an event to Kafka [{}] for the user: {}", TOPIC_USER_REGISTERED, event.getUserId());
        kafkaTemplate.send(TOPIC_USER_REGISTERED, event.getUserId().toString(), event);
    }

    public void sendUserMailConfirmationEvent(UserEmailConfirmationEvent event) {
        log.info("Sending an event to Kafka [{}] for the user: {}", TOPIC_USER_MAIL_CONFIRMATION, event.userId());
        kafkaTemplate.send(TOPIC_USER_MAIL_CONFIRMATION, event.userId().toString(), event);
    }
}
