package com.microservices.socialconnect.dto.userevent;

import lombok.Data;

import java.time.Instant;

@Data
public class UserFollowedEvent {
    private String followerUsername;
    private String followeeUsername;
    private Instant occurredAt;
}
