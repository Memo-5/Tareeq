package com.tareeq;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tareeq.audit.AuditLog;
import com.tareeq.audit.AuditLogRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuditLoggingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void recordsActorAndCauseForErrorsAndAuthEvents() throws Exception {
        // 1. Register user
        String email = "audit.tester@tareeq.dev";
        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "Secret123!",
                                "fullName", "Audit Tester"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(header().exists("X-Request-Id"))
                .andReturn();

        String token = objectMapper.readTree(regResult.getResponse().getContentAsString()).get("token").asText();

        // 2. Trigger an authenticated error (missing profile for recommendations or invalid roadmap slug)
        MvcResult errorResult = mockMvc.perform(post("/api/roadmaps/generate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fieldSlug\":\"non-existent-field\"}"))
                .andExpect(status().isNotFound())
                .andExpect(header().exists("X-Request-Id"))
                .andReturn();

        JsonNode errorJson = objectMapper.readTree(errorResult.getResponse().getContentAsString());
        String traceId = errorJson.get("traceId").asText();
        assertThat(traceId).isNotBlank();
        assertThat(errorJson.get("path").asText()).isEqualTo("/api/roadmaps/generate");

        List<AuditLog> traceLogs = auditLogRepository.findByTraceIdOrderByCreatedAtAsc(traceId);
        assertThat(traceLogs).hasSize(1);
        AuditLog recordedError = traceLogs.get(0);
        assertThat(recordedError.getEventType()).isEqualTo("ERROR");
        assertThat(recordedError.getActorEmail()).isEqualTo(email);
        assertThat(recordedError.getActorUserId()).isNotNull();
        assertThat(recordedError.getStatusCode()).isEqualTo(404);
        assertThat(recordedError.getErrorType()).isEqualTo("ApiException");
        assertThat(recordedError.getErrorMessage()).isNotBlank();

        // 3. Trigger a failed login and confirm attempted email is audited
        MvcResult failedLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", email,
                                "password", "WrongPassword123"
                        ))))
                .andExpect(status().isUnauthorized())
                .andReturn();

        String loginTraceId = failedLogin.getResponse().getHeader("X-Request-Id");
        List<AuditLog> loginLogs = auditLogRepository.findByTraceIdOrderByCreatedAtAsc(loginTraceId);
        assertThat(loginLogs).isNotEmpty();
        assertThat(loginLogs.get(0).getActorEmail()).isEqualTo(email);
        assertThat(loginLogs.get(0).getEventType()).isEqualTo("AUTH_FAILURE");

        // 4. Learner can view own activity, but cannot access admin audit endpoints
        MvcResult myActivity = mockMvc.perform(get("/api/audit/my-activity")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(objectMapper.readTree(myActivity.getResponse().getContentAsString()).get("content").size())
                .isGreaterThanOrEqualTo(1);

        mockMvc.perform(get("/api/audit/errors")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
