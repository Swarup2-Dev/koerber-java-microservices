package com.koerber.order.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(DownstreamServiceException.class)
  public ResponseEntity<ApiError> handleDownstream(DownstreamServiceException ex, HttpServletRequest req) {
    return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
        .body(ApiError.builder()
            .timestamp(OffsetDateTime.now())
            .status(502)
            .error("BAD_GATEWAY")
            .message(ex.getMessage())
            .path(req.getRequestURI())
            .build());
  }
}
