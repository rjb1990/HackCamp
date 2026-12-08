package com.dematic.broker.controller;
// Handles exceptions thrown by the API and converts them into appropriate HTTP responses.

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.dematic.broker.model.ApiError;
// Global exception handler for the API.

@RestControllerAdvice // This annotation makes the class a global exception handler for REST controllers.
public class ApiExceptionHandler {
    // Handles exceptions thrown by the API and converts them into appropriate HTTP responses.
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> status(ResponseStatusException exception) 
    {
        HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
        return ResponseEntity.status(status).body(new ApiError(status.getReasonPhrase(), exception.getReason()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class) // Handles HttpMessageNotReadableException and converts it into a 400 Bad Request response.
    public ResponseEntity<ApiError> httpMessageNotReadable(HttpMessageNotReadableException exception) 
    {
        return ResponseEntity.badRequest().body(new ApiError("400 Bad Request", "Invalid request payload."));
    } 

    @ExceptionHandler(IllegalArgumentException.class) // Handles IllegalArgumentException and converts it into a 422 Unprocessable Entity response.
    public ResponseEntity<ApiError> illegalArgument(IllegalArgumentException exception) 
    {
        return ResponseEntity.badRequest().body(new ApiError("422", "Invalid argument given."));
    }
}