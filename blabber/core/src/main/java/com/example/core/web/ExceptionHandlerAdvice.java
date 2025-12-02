package com.example.core.web;

import com.example.core.exception.BlabberException;
import com.example.core.web.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class ExceptionHandlerAdvice {

    @ExceptionHandler(BlabberException.class)
    public ResponseEntity<ErrorResponse> blabberExceptionHandler(BlabberException ex) {
        log.error("Blabber exception", ex);
        return response(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    private ResponseEntity<ErrorResponse> response(HttpStatus status, String message) {
        var errorResponseBody = ErrorResponse.builder()
                .message(message)
                .build();
        return ResponseEntity.status(status).body(errorResponseBody);
    }

}