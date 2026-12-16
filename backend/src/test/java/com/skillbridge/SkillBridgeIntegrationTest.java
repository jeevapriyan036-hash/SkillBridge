package com.skillbridge;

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

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SkillBridgeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicCatalogEndpointsReturnSeededRolesAndSkills() throws Exception {
        MvcResult rolesResult = mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode roles = objectMapper.readTree(rolesResult.getResponse().getContentAsString());
        assertThat(roles).hasSize(6);

        MvcResult skillsResult = mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode skills = objectMapper.readTree(skillsResult.getResponse().getContentAsString());
        assertThat(skills.size()).isGreaterThanOrEqualTo(19);
    }

    @Test
    void protectedEndpointsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/profile")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/student-skills")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/gap-analysis")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/roadmap")).andExpect(status().isUnauthorized());
    }

    @Test
    void fullStudentFlowAuthIsolationGapAnalysisAndRoadmap() throws Exception {
        // 1. Fetch roles to find Java Developer roleId
        JsonNode roles = objectMapper.readTree(
                mockMvc.perform(get("/api/roles")).andReturn().getResponse().getContentAsString()
        );
        long javaRoleId = -1;
        long javaSkillId = -1;
        long sqlSkillId = -1;
        for (JsonNode role : roles) {
            if ("Java Developer".equals(role.get("name").asText())) {
                javaRoleId = role.get("id").asLong();
                for (JsonNode req : role.get("requiredSkills")) {
                    if ("Java".equals(req.get("skillName").asText())) {
                        javaSkillId = req.get("skillId").asLong();
                    }
                    if ("SQL".equals(req.get("skillName").asText())) {
                        sqlSkillId = req.get("skillId").asLong();
                    }
                }
            }
        }
        assertThat(javaRoleId).isPositive();
        assertThat(javaSkillId).isPositive();
        assertThat(sqlSkillId).isPositive();

        // 2. Register Student A
        String studentAToken = registerAndGetToken("Asha Verma", "asha@uni.edu", "Secret123!", javaRoleId);

        // Duplicate email registration must return 409 Conflict
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Asha Duplicate",
                                "email", "asha@uni.edu",
                                "password", "Secret123!"
                        ))))
                .andExpect(status().isConflict());

        // Login works with BCrypt verification
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "asha@uni.edu",
                                "password", "Secret123!"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());

        // Wrong password rejected with 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "asha@uni.edu",
                                "password", "WrongPass!"
                        ))))
                .andExpect(status().isUnauthorized());

        // 3. Student A adds Java=INTERMEDIATE(2) and SQL=INTERMEDIATE(2)
        MvcResult addJava = mockMvc.perform(post("/api/student-skills")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "skillId", javaSkillId,
                                "level", "INTERMEDIATE"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long studentAJavaSkillEntryId = objectMapper.readTree(addJava.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate skill for same student is rejected
        mockMvc.perform(post("/api/student-skills")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "skillId", javaSkillId,
                                "level", "ADVANCED"
                        ))))
                .andExpect(status().isConflict());

        // MISSING cannot be added as an assessed skill
        mockMvc.perform(post("/api/student-skills")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "skillId", sqlSkillId,
                                "level", "MISSING"
                        ))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/student-skills")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "skillId", sqlSkillId,
                                "level", "INTERMEDIATE"
                        ))))
                .andExpect(status().isCreated());

        // 4. Register Student B and verify Student B cannot access/edit/delete Student A's skill entry
        String studentBToken = registerAndGetToken("Rohan Patel", "rohan@uni.edu", "Secret123!", javaRoleId);
        mockMvc.perform(put("/api/student-skills/" + studentAJavaSkillEntryId)
                        .header("Authorization", "Bearer " + studentBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("level", "ADVANCED"))))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/student-skills/" + studentAJavaSkillEntryId)
                        .header("Authorization", "Bearer " + studentBToken))
                .andExpect(status().isNotFound());

        // 5. Verify Gap Analysis for Student A (Java Developer requires: Java=3, OOP=3, SQL=2, SpringBoot=2, REST=2, Git=2 -> total=14)
        // Student A has Java=2 (earned 2/3), SQL=2 (earned 2/2). Total earned = 4/14 = 28.6%
        MvcResult gapResult = mockMvc.perform(get("/api/gap-analysis")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roleName").value("Java Developer"))
                .andExpect(jsonPath("$.earnedPoints").value(4))
                .andExpect(jsonPath("$.totalRequiredPoints").value(14))
                .andExpect(jsonPath("$.skillsMetCount").value(1))
                .andExpect(jsonPath("$.skillsPartialCount").value(1))
                .andExpect(jsonPath("$.skillsMissingCount").value(4))
                .andReturn();
        JsonNode gapJson = objectMapper.readTree(gapResult.getResponse().getContentAsString());
        assertThat(gapJson.get("overallReadinessPercent").asDouble()).isEqualTo(28.6);

        // 6. Verify Roadmap excludes met SQL skill and allows progress update
        MvcResult roadmapResult = mockMvc.perform(get("/api/roadmap")
                        .header("Authorization", "Bearer " + studentAToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode roadmapJson = objectMapper.readTree(roadmapResult.getResponse().getContentAsString());
        assertThat(roadmapJson.get("skillGroups")).hasSize(5);
        long firstStepId = roadmapJson.get("skillGroups").get(0).get("steps").get(0).get("stepId").asLong();

        mockMvc.perform(patch("/api/roadmap/steps/" + firstStepId + "/status")
                        .header("Authorization", "Bearer " + studentAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "COMPLETED",
                                "notes", "Finished module and exercises"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.notes").value("Finished module and exercises"));
    }

    private String registerAndGetToken(String name, String email, String password, long roleId) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", name,
                                "email", email,
                                "password", password,
                                "college", "State Engineering College",
                                "degree", "B.Tech Computer Science",
                                "yearOfStudy", "3rd Year",
                                "targetCareerRoleId", roleId
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }
}
