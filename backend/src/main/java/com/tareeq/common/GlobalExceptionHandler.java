package com.tareeq.common;

import com.tareeq.audit.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception translator producing structured JSON error payloads,
 * correlated logs, and persistent audit error records.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final AuditService auditService;

    public GlobalExceptionHandler(AuditService auditService) {
        this.auditService = auditService;
    }

    public record ErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path,
            String traceId,
            Map<String, String> fieldErrors
    ) {}

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex, HttpServletRequest request) {
        HttpStatus status = ex.getStatus();
        String traceId = auditService.resolveTraceId(request);
        AuditService.Actor actor = auditService.resolveCurrentActor();
        log.warn("API error [traceId={}, actor={}, method={}, path={}, status={}]: {}",
                traceId, actor.email(), request.getMethod(), request.getRequestURI(), status.value(), ex.getMessage());
        auditService.recordError(request, status.value(), ex, ex.getMessage(), status.is5xxServerError());
        return ResponseEntity.status(status).body(new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                traceId,
                Map.of()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        String traceId = auditService.resolveTraceId(request);
        AuditService.Actor actor = auditService.resolveCurrentActor();
        String detail = "Validation failed: " + errors;
        log.warn("Validation error [traceId={}, actor={}, method={}, path={}]: {}",
                traceId, actor.email(), request.getMethod(), request.getRequestURI(), errors);
        auditService.recordError(request, HttpStatus.BAD_REQUEST.value(), ex, detail, false);
        return ResponseEntity.badRequest().body(new ErrorResponse(
                Instant.now(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Validation failed",
                request.getRequestURI(),
                traceId,
                errors
        ));
    }

    @ExceptionHandler({NoResourceFoundException.class, HttpRequestMethodNotSupportedException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErrorResponse> handleClientProtocolErrors(Exception ex, HttpServletRequest request) {
        HttpStatus status = ex instanceof NoResourceFoundException
                ? HttpStatus.NOT_FOUND
                : (ex instanceof HttpRequestMethodNotSupportedException ? HttpStatus.METHOD_NOT_ALLOWED : HttpStatus.BAD_REQUEST);
        String traceId = auditService.resolveTraceId(request);
        AuditService.Actor actor = auditService.resolveCurrentActor();
        log.warn("Client request error [traceId={}, actor={}, method={}, path={}, status={}]: {}",
                traceId, actor.email(), request.getMethod(), request.getRequestURI(), status.value(), ex.getMessage());
        auditService.recordError(request, status.value(), ex, ex.getMessage(), false);
        return ResponseEntity.status(status).body(new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                traceId,
                Map.of()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex, HttpServletRequest request) {
        String traceId = auditService.resolveTraceId(request);
        AuditService.Actor actor = auditService.resolveCurrentActor();
        log.error("Unexpected error [traceId={}, actor={}, method={}, path={}]: {}",
                traceId, actor.email(), request.getMethod(), request.getRequestURI(), ex.getMessage(), ex);
        auditService.recordError(request, HttpStatus.INTERNAL_SERVER_ERROR.value(), ex,
                ex.getMessage() != null ? ex.getMessage() : "Unexpected error", true);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ErrorResponse(
                Instant.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                ex.getMessage() != null ? ex.getMessage() : "Unexpected error",
                request.getRequestURI(),
                traceId,
                Map.of()
        ));
    }
}
