package com.restservice.config;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.validation.BindException;
import jakarta.validation.ConstraintViolationException;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@ControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class) // @RequestBody validation
    public ResponseEntity<Map<String, Object>> handleBodyValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(fe -> fe.getField(),
                        fe -> Optional.ofNullable(fe.getDefaultMessage()).orElse("Invalid value"), (a, b) -> a,
                        LinkedHashMap::new));
        return ResponseEntity.badRequest().body(error("Validation failed", errors));
    }

    @ExceptionHandler(BindException.class) // @ModelAttribute binding
    public ResponseEntity<Map<String, Object>> handleBindException(BindException ex) {
        Map<String, String> errors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(fe -> fe.getField(),
                        fe -> Optional.ofNullable(fe.getDefaultMessage()).orElse("Invalid value"), (a, b) -> a,
                        LinkedHashMap::new));
        return ResponseEntity.badRequest().body(error("Validation failed", errors));
    }

    @ExceptionHandler(ConstraintViolationException.class) // @RequestParam/@PathVariable
    public ResponseEntity<Map<String, Object>> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(v -> v.getPropertyPath().toString(),
                        v -> Optional.ofNullable(v.getMessage()).orElse("Invalid value"), (a, b) -> a,
                        LinkedHashMap::new));
        return ResponseEntity.badRequest().body(error("Validation failed", errors));
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, Object>> handleParamIssues(Exception ex) {
        return ResponseEntity.badRequest().body(error("Bad request", Map.of("param", ex.getMessage())));
    }

    private Map<String, Object> error(String message, Map<String, String> errors) {
        return new LinkedHashMap<>() {
            {
                put("timestamp", Instant.now().toString());
                put("message", message);
                put("errors", errors);
            }
        };
    }
}
