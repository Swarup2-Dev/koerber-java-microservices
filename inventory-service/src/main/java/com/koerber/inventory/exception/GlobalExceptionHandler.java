package com.koerber.inventory.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ProductNotFoundException.class)
  public ResponseEntity<ApiError> handleNotFound(ProductNotFoundException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(ApiError.builder()
            .timestamp(OffsetDateTime.now())
            .status(404)
            .error("NOT_FOUND")
            .message(ex.getMessage())
            .path(req.getRequestURI())
            .build());
  }

  @ExceptionHandler(InsufficientStockException.class)
  public ResponseEntity<ApiError> handleConflict(InsufficientStockException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(ApiError.builder()
            .timestamp(OffsetDateTime.now())
            .status(409)
            .error("CONFLICT")
            .message(ex.getMessage())
            .path(req.getRequestURI())
            .build());
  }
}
