package com.oa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudyRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final Long TEST_USER_ID = 1L;

    @Test
    void testGetStats() throws Exception {
        mockMvc.perform(get("/api/study/record/stats")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalHours").isNumber())
                .andExpect(jsonPath("$.data.completedCourses").isNumber());
    }

    @Test
    void testGetRecentRecords() throws Exception {
        mockMvc.perform(get("/api/study/record/recent")
                        .param("limit", "5")
                        .requestAttr("userId", TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }
}
