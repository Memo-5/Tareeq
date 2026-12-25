package com.tareeq.audit;

import com.tareeq.auth.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

/**
 * REST endpoints for inspecting audit trails and error root causes.
 */
@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditLogRepository auditLogRepository;

    public AuditController(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public record AuditLogView(
            Long id,
            String traceId,
            String eventType,
            Long actorUserId,
            String actorEmail,
            String clientIp,
            String httpMethod,
            String requestPath,
            int statusCode,
            String actionSummary,
            String errorType,
            String errorMessage,
            String stackTrace,
            Long durationMs,
            Instant createdAt
    ) {
        public static AuditLogView from(AuditLog log) {
            return new AuditLogView(
                    log.getId(),
                    log.getTraceId(),
                    log.getEventType(),
                    log.getActorUserId(),
                    log.getActorEmail(),
                    log.getClientIp(),
                    log.getHttpMethod(),
                    log.getRequestPath(),
                    log.getStatusCode(),
                    log.getActionSummary(),
                    log.getErrorType(),
                    log.getErrorMessage(),
                    log.getStackTrace(),
                    log.getDurationMs(),
                    log.getCreatedAt()
            );
        }
    }

    @GetMapping("/my-activity")
    public Page<AuditLogView> myActivity(@AuthenticationPrincipal User user,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return auditLogRepository
                .findByActorUserIdOrderByCreatedAtDesc(user.getId(), PageRequest.of(Math.max(page, 0), safeSize))
                .map(AuditLogView::from);
    }

    @GetMapping("/logs")
    public Page<AuditLogView> allLogs(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "50") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return auditLogRepository
                .findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page, 0), safeSize))
                .map(AuditLogView::from);
    }

    @GetMapping("/errors")
    public Page<AuditLogView> errorLogs(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "50") int size) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        return auditLogRepository
                .findByEventTypeOrderByCreatedAtDesc("ERROR", PageRequest.of(Math.max(page, 0), safeSize))
                .map(AuditLogView::from);
    }

    @GetMapping("/trace/{traceId}")
    public List<AuditLogView> byTraceId(@PathVariable String traceId) {
        return auditLogRepository.findByTraceIdOrderByCreatedAtAsc(traceId)
                .stream()
                .map(AuditLogView::from)
                .toList();
    }
}
