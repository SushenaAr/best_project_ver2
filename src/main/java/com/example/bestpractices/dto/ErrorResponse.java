package com.example.bestpractices.dto;

import lombok.Builder;
import lombok.Value;
import org.springframework.http.HttpStatus;

import java.time.Instant;

@Value
@Builder
public class ErrorResponse {
    String error;
    String message;
    Instant timestamp;
    String path;
    HttpStatus status;
}
