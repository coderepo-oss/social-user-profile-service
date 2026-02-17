package com.microservices.userprofileservice.exception;

import lombok.Data;
import org.springframework.http.HttpStatusCode;

@Data
public class ExternalServiceException extends RuntimeException{
    private String message;
    private HttpStatusCode httpStatus;

    public ExternalServiceException(String message, HttpStatusCode httpStatus){
        this.message = message;
        this.httpStatus = httpStatus;
    }
    public ExternalServiceException(String message){
        this.message = message;
        this.httpStatus = HttpStatusCode.valueOf(500);
    }
}
