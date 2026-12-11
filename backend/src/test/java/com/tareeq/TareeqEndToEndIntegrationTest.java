package com.tareeq;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TareeqEndToEndIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullLearnerJourneyWorksEndToEnd() throws Exception {
        // 1. Register a learner
        String registerJson = objectMapper.writeValueAsString(Map.of(
                "email", "mahmoud.test@tareeq.dev",
                "password", "Secret123!",
                "fullName", "Mahmoud Test"
        ));

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode regNode = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String token = regNode.get("token").asText();
        assertThat(token).isNotBlank();

        // 2. Save learner background & circumstances profile
        String profileJson = objectMapper.writeValueAsString(Map.ofEntries(
                Map.entry("age", 25),
                Map.entry("countryCode", "EG"),
                Map.entry("city", "Cairo"),
                Map.entry("educationLevel", "BACHELORS"),
                Map.entry("academicMajor", "Computer Science"),
                Map.entry("yearsOfExperience", 1),
                Map.entry("currentRole", "Junior Support"),
                Map.entry("priorSkills", List.of("git", "sql")),
                Map.entry("weeklyHoursAvailable", 16),
                Map.entry("budgetLevel", "FREE"),
                Map.entry("primaryGoal", "JOB"),
                Map.entry("preferredResourceTypes", List.of("VIDEO", "PROJECT")),
                Map.entry("preferredLanguage", "ar"),
                Map.entry("relocationWillingness", "OPEN"),
                Map.entry("englishProficiency", "INTERMEDIATE"),
                Map.entry("bioNotes", "Looking for a structured backend engineering career")
        ));

        mockMvc.perform(put("/api/profile")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(profileJson))
                .andExpect(status().isOk());

        // 3. Get personalized career field recommendations
        MvcResult recResult = mockMvc.perform(get("/api/fields/recommend")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode recs = objectMapper.readTree(recResult.getResponse().getContentAsString());
        assertThat(recs.isArray()).isTrue();
        assertThat(recs.size()).isEqualTo(6);
        assertThat(recs.get(0).get("fitScore").asInt()).isBetween(40, 99);

        // 4. Generate adaptive roadmap for Java & Spring Boot
        MvcResult roadmapResult = mockMvc.perform(post("/api/roadmaps/generate")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fieldSlug\":\"backend-java-spring\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode roadmap = objectMapper.readTree(roadmapResult.getResponse().getContentAsString());
        long roadmapId = roadmap.get("id").asLong();
        assertThat(roadmap.get("phases").size()).isEqualTo(3);
        // git and sql were in priorSkills and marked skippableIfKnown=true, so 2 steps fast-tracked!
        assertThat(roadmap.get("completedSteps").asInt()).isEqualTo(2);
        assertThat(roadmap.get("nextBestAction").get("stepId").isNull()).isFalse();

        long nextStepId = roadmap.get("nextBestAction").get("stepId").asLong();

        // 5. Update next step to COMPLETED and log daily check-in
        MvcResult updatedStepResult = mockMvc.perform(patch("/api/roadmaps/steps/" + nextStepId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"COMPLETED\",\"userNotes\":\"Finished Java OOP exercises\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode updatedRoadmap = objectMapper.readTree(updatedStepResult.getResponse().getContentAsString());
        assertThat(updatedRoadmap.get("completedSteps").asInt()).isEqualTo(3);

        MvcResult checkInResult = mockMvc.perform(post("/api/roadmaps/" + roadmapId + "/check-ins")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"minutesStudied\":90,\"mood\":\"ENERGIZED\",\"reflectionNote\":\"Great progress today\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode afterCheckIn = objectMapper.readTree(checkInResult.getResponse().getContentAsString());
        assertThat(afterCheckIn.get("currentStreakDays").asInt()).isEqualTo(1);
        assertThat(afterCheckIn.get("totalMinutesStudied").asInt()).isEqualTo(90);

        // 6. Verify personalized tech news highlights impact on backend-java-spring
        MvcResult newsResult = mockMvc.perform(get("/api/news/personalized")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode news = objectMapper.readTree(newsResult.getResponse().getContentAsString());
        assertThat(news.size()).isGreaterThanOrEqualTo(5);
        assertThat(news.get(0).get("primaryPersonalImpact").get("fieldSlug").asText()).isEqualTo("backend-java-spring");

        // 7. Verify global opportunities matched to profile
        MvcResult oppResult = mockMvc.perform(get("/api/opportunities/personalized")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode opps = objectMapper.readTree(oppResult.getResponse().getContentAsString());
        assertThat(opps.size()).isGreaterThanOrEqualTo(4);
        assertThat(opps.get(0).get("personalFitScore").asInt()).isBetween(30, 99);
        assertThat(opps.get(0).get("personalNoteAr").asText()).isNotBlank();
    }
}
