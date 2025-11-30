package com.eat_and_work.auth_service.event;

import com.eat_and_work.auth_service.enitity.User;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishUserRegistered(User user) {
        // Kafka disabled - just log the event
        log.info("UserRegistered event (not published to Kafka): user ID={}, email={}, tenant={}", 
            user.getId(), user.getEmail(), user.getTenantId());
    }

    public void publishEmailVerified(User user) {
        // Kafka disabled - just log the event
        log.info("EmailVerified event (not published to Kafka): user ID={}, email={}", 
            user.getId(), user.getEmail());
    }

    public void publishPasswordReset(User user) {
        // Kafka disabled - just log the event
        log.info("PasswordReset event (not published to Kafka): user ID={}, email={}", 
            user.getId(), user.getEmail());
    }
}