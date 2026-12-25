package com.tareeq.audit;

import com.tareeq.auth.User;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.UUID;

/**
 * Central service for persisting structured audit and error logs with actor identity and trace correlation.
 */
@Service
public class AuditService {

    public static final String TRACE_ID_KEY = "traceId";
    public static final String USER_ID_KEY = "userId";
    public static final String USER_EMAIL_KEY = "userEmail";
    public static final String CLIENT_IP_KEY = "clientIp";
    public static final String AUDIT_RECORDED_ATTR = "tareeq.audit.recorded";
    public static final String REQUEST_START_ATTR = "tareeq.request.startMs";

    private static final int MAX_STACK_TRACE_LENGTH = 4000;
    private static final int MAX_PATH_LENGTH = 300;
    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public record Actor(Long userId, String email) {}

    public Actor resolveCurrentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User user) {
            return new Actor(user.getId(), user.getEmail());
        }
        return new Actor(null, "anonymous");
    }

    public String resolveTraceId(HttpServletRequest request) {
        String mdcTrace = MDC.get(TRACE_ID_KEY);
        if (mdcTrace != null && !mdcTrace.isBlank()) {
            return mdcTrace;
        }
        if (request != null) {
            String header = request.getHeader("X-Request-Id");
            if (header != null && !header.isBlank()) {
                return header.trim().substring(0, Math.min(header.trim().length(), 64));
            }
        }
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public String resolveClientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String firstHop = forwarded.split(",")[0].trim();
            return firstHop.substring(0, Math.min(firstHop.length(), 64));
        }
        String remote = request.getRemoteAddr();
        return remote != null ? remote.substring(0, Math.min(remote.length(), 64)) : "unknown";
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordError(HttpServletRequest request,
                            int statusCode,
                            Throwable ex,
                            String messageOverride,
                            boolean includeStackTrace) {
        Actor actor = resolveCurrentActor();
        String traceId = resolveTraceId(request);
        String clientIp = resolveClientIp(request);
        String method = request != null ? request.getMethod() : null;
        String path = truncate(request != null ? request.getRequestURI() : null, MAX_PATH_LENGTH);
        Long durationMs = computeDuration(request);

        String errorType = ex != null ? ex.getClass().getSimpleName() : "HttpError";
        String errorMessage = messageOverride != null
                ? messageOverride
                : (ex != null && ex.getMessage() != null ? ex.getMessage() : "Request failed with status " + statusCode);

        AuditLog entry = new AuditLog();
        entry.setTraceId(traceId);
        entry.setEventType("ERROR");
        entry.setActorUserId(actor.userId());
        entry.setActorEmail(actor.email());
        entry.setClientIp(clientIp);
        entry.setHttpMethod(method);
        entry.setRequestPath(path);
        entry.setStatusCode(statusCode);
        entry.setActionSummary(method != null && path != null ? method + " " + path : "Error");
        entry.setErrorType(truncate(errorType, 150));
        entry.setErrorMessage(errorMessage);
        if (includeStackTrace && ex != null) {
            entry.setStackTrace(truncate(extractStackTrace(ex), MAX_STACK_TRACE_LENGTH));
        }
        entry.setDurationMs(durationMs);

        saveSafely(entry, request);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordEvent(HttpServletRequest request,
                            String eventType,
                            int statusCode,
                            String summary,
                            String overrideActorEmail,
                            String errorMessage) {
        Actor actor = resolveCurrentActor();
        String traceId = resolveTraceId(request);
        String clientIp = resolveClientIp(request);
        String method = request != null ? request.getMethod() : null;
        String path = truncate(request != null ? request.getRequestURI() : null, MAX_PATH_LENGTH);
        Long durationMs = computeDuration(request);

        AuditLog entry = new AuditLog();
        entry.setTraceId(traceId);
        entry.setEventType(eventType);
        entry.setActorUserId(actor.userId());
        entry.setActorEmail(overrideActorEmail != null ? truncate(overrideActorEmail, 190) : actor.email());
        entry.setClientIp(clientIp);
        entry.setHttpMethod(method);
        entry.setRequestPath(path);
        entry.setStatusCode(statusCode);
        entry.setActionSummary(truncate(summary, 255));
        entry.setErrorMessage(errorMessage);
        entry.setDurationMs(durationMs);

        saveSafely(entry, request);
    }

    private void saveSafely(AuditLog entry, HttpServletRequest request) {
        if (request != null) {
            request.setAttribute(AUDIT_RECORDED_ATTR, Boolean.TRUE);
        }
        try {
            auditLogRepository.save(entry);
        } catch (Exception persistenceEx) {
            log.error("Failed to persist audit log entry [traceId={}, eventType={}]: {}",
                    entry.getTraceId(), entry.getEventType(), persistenceEx.getMessage());
        }
    }

    private Long computeDuration(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        Object startAttr = request.getAttribute(REQUEST_START_ATTR);
        if (startAttr instanceof Long startMs) {
            return Math.max(0L, System.currentTimeMillis() - startMs);
        }
        return null;
    }

    private static String extractStackTrace(Throwable ex) {
        StringWriter sw = new StringWriter();
        ex.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    private static String truncate(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen);
    }
}
