package com.microservices.userprofileservice.exception;

import com.microservices.socialconnect.dto.errorresponse.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationErrors(MethodArgumentNotValidException ex) {
        ErrorDto errorDto = new ErrorDto();
        List<String> errors = new ArrayList<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errors.add(error.getDefaultMessage());
        });
        errorDto.setErrorMessages(errors);
        return ResponseEntity.badRequest().body(errorDto);
    }

    @ExceptionHandler(ExternalServiceException.class)
    public ResponseEntity<?> handleExternalServiceException(ExternalServiceException ex) {
        ErrorDto errorDto = new ErrorDto();
        List<String> errors = new ArrayList<>();
        errors.add(ex.getMessage());
        errorDto.setErrorMessages(errors);
        return ResponseEntity.status(ex.getHttpStatus()).body(errorDto);
    }

    @ExceptionHandler(SocialConnectException.class)
    public ResponseEntity<?> handleProfileNotFound(SocialConnectException exception) {
        ErrorDto errorDto = new ErrorDto();
        List<String> errors = new ArrayList<>();
        errors.add(exception.getMessage());
        errorDto.setErrorMessages(errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorDto);
    }

}
