package com.example.demo.jws_session10_bai1.exception;

import com.example.demo.jws_session10_bai1.dto.CartItemRequest;
import com.example.demo.jws_session10_bai1.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        logSuspiciousCartInput(exception.getBindingResult().getTarget(), request);
        log.warn(
                "Validation failed method={} uri={} errors={}",
                request.getMethod(),
                request.getRequestURI(),
                errors
        );

        return ResponseEntity
                .badRequest()
                .body(new ErrorResponse("Du lieu dau vao khong hop le", errors));
    }

    @ExceptionHandler(CartItemNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleCartItemNotFoundException(
            CartItemNotFoundException exception,
            HttpServletRequest request
    ) {
        log.warn(
                "Cart item not found method={} uri={} message={}",
                request.getMethod(),
                request.getRequestURI(),
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(exception.getMessage(), Map.of()));
    }

    private void logSuspiciousCartInput(Object target, HttpServletRequest request) {
        if (!(target instanceof CartItemRequest cartItemRequest)) {
            return;
        }

        boolean blankProductId = cartItemRequest.getProductId() == null || cartItemRequest.getProductId().isBlank();
        boolean nonPositiveQuantity = cartItemRequest.getQuantity() != null && cartItemRequest.getQuantity() <= 0;

        if (blankProductId || nonPositiveQuantity) {
            log.warn(
                    "Suspicious cart input method={} uri={} userId={} productId={} quantity={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    cartItemRequest.getUserId(),
                    cartItemRequest.getProductId(),
                    cartItemRequest.getQuantity()
            );
        }
    }
}
