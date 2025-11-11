package com.restservice.config;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.validation.ConstraintViolationException;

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
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("timestamp", Instant.now().toString());
        map.put("message", message);
        map.put("errors", errors);
        return map;
    }
}
