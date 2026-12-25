package com.tareeq.audit;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Populates SLF4J MDC with traceId, actor identity, and client IP for every request,
 * emits structured request logs, and ensures unhandled HTTP errors or mutating actions are audited.
 */
@Component
public class RequestAuditFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestAuditFilter.class);
    private static final Set<String> MUTATING_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final AuditService auditService;

    public RequestAuditFilter(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        long startMs = System.currentTimeMillis();
        request.setAttribute(AuditService.REQUEST_START_ATTR, startMs);

        String traceId = auditService.resolveTraceId(request);
        String clientIp = auditService.resolveClientIp(request);
        AuditService.Actor actor = auditService.resolveCurrentActor();

        MDC.put(AuditService.TRACE_ID_KEY, traceId);
        MDC.put(AuditService.CLIENT_IP_KEY, clientIp);
        MDC.put(AuditService.USER_ID_KEY, actor.userId() != null ? String.valueOf(actor.userId()) : "anonymous");
        MDC.put(AuditService.USER_EMAIL_KEY, actor.email());
        response.setHeader("X-Request-Id", traceId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            AuditService.Actor finalActor = auditService.resolveCurrentActor();
            MDC.put(AuditService.USER_ID_KEY, finalActor.userId() != null ? String.valueOf(finalActor.userId()) : "anonymous");
            MDC.put(AuditService.USER_EMAIL_KEY, finalActor.email());

            long durationMs = Math.max(0L, System.currentTimeMillis() - startMs);
            int status = response.getStatus();
            String method = request.getMethod();
            String path = request.getRequestURI();

            boolean alreadyRecorded = Boolean.TRUE.equals(request.getAttribute(AuditService.AUDIT_RECORDED_ATTR));
            if (status >= 500) {
                log.error("HTTP {} {} -> {} ({} ms) [actor={}, ip={}]",
                        method, path, status, durationMs, finalActor.email(), clientIp);
                if (!alreadyRecorded) {
                    auditService.recordError(request, status, null, "HTTP " + status + " Server Error", false);
                }
            } else if (status >= 400) {
                log.warn("HTTP {} {} -> {} ({} ms) [actor={}, ip={}]",
                        method, path, status, durationMs, finalActor.email(), clientIp);
                if (!alreadyRecorded) {
                    auditService.recordError(request, status, null, "HTTP " + status + " Client/Security Error", false);
                }
            } else {
                log.info("HTTP {} {} -> {} ({} ms) [actor={}]",
                        method, path, status, durationMs, finalActor.email());
                if (!alreadyRecorded && MUTATING_METHODS.contains(method) && !path.startsWith("/api/audit")) {
                    auditService.recordEvent(request, "API_ACTION", status, method + " " + path, null, null);
                }
            }

            MDC.remove(AuditService.TRACE_ID_KEY);
            MDC.remove(AuditService.CLIENT_IP_KEY);
            MDC.remove(AuditService.USER_ID_KEY);
            MDC.remove(AuditService.USER_EMAIL_KEY);
        }
    }
}
