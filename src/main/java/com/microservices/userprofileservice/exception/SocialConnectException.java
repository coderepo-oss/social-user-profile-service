package com.microservices.userprofileservice.exception;

public class SocialConnectException extends RuntimeException {
    public SocialConnectException(String message) {
        super(message);
    }
}
