package com.microservices.userprofileservice.service;

import com.microservices.socialconnect.dto.userevent.UserEvent;
import com.microservices.socialconnect.dto.userevent.UserFollowedEvent;
import com.microservices.userprofileservice.entity.Followers;
import com.microservices.userprofileservice.exception.SocialConnectException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Service
public class UserEventProducer {
    private static final String TOPIC = "user.events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public UserEventProducer(KafkaTemplate<String, String> kafkaTemplate,
                             ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishUserFollowedEvent(Followers followersObject) {
        try {
            UserEvent userEvent = new UserEvent();
            userEvent.setEventId(UUID.randomUUID().toString());
            userEvent.setEventType("USER_FOLLOWED");

            UserFollowedEvent followedEvent = new UserFollowedEvent();

            followedEvent.setFollowerUsername(followersObject.getFollower());
            followedEvent.setFolloweeUsername(followersObject.getFollowee());
            followedEvent.setOccurredAt(Instant.now());

            userEvent.setEvent(followedEvent);

            String message = objectMapper.writeValueAsString(userEvent);

            followersObject.setEventId(userEvent.getEventId());

            kafkaTemplate.send(TOPIC, userEvent.getEventId(), message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to publish USER_FOLLOWED event", e);
        }
    }

    public void publishUserUnfollowedUserEvent(Followers followersObject) {
        try {
            UserEvent userEvent = new UserEvent();
            userEvent.setEventId(followersObject.getEventId());
            userEvent.setEventType("USER_UNFOLLOWED");
            String message = objectMapper.writeValueAsString(userEvent);
            kafkaTemplate.send(TOPIC, followersObject.getEventId(), message);
        } catch (Exception e) {
            throw new SocialConnectException(e.getMessage());
        }
    }
}