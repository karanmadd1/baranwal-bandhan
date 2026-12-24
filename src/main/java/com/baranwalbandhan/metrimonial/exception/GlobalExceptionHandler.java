package com.baranwalbandhan.metrimonial.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class GlobalExceptionHandler {

    private final ResponseEntity response;

    public GlobalExceptionHandler(CustomException ex) {
        HttpStatus status = ex.getStatus() != null ? ex.getStatus() : HttpStatus.BAD_REQUEST;
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", ex.getMessage());
        this.response = ResponseEntity.status(status).body(body);
    }

    public ResponseEntity getResponse() {
        return response;
    }
}
