package com.microservices.socialconnect.dto.userevent;

import lombok.Data;

@Data
public class UserEvent<T> {
    private String eventId;
    private String eventType;
    private T event;
}
