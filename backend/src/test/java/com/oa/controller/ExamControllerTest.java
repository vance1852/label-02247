package com.oa.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.Exam;
import com.oa.mapper.ExamMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("考试接口测试")
class ExamControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExamMapper examMapper;

    private String token;
    private Long testExamId;

    @BeforeEach
    void setUp() throws Exception {
        // 登录获取token
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("username", "admin");
        loginRequest.put("password", "123456");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        String response = result.getResponse().getContentAsString();
        Map<String, Object> responseMap = objectMapper.readValue(response, Map.class);
        if (responseMap.get("data") != null) {
            Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
            token = (String) data.get("token");
        }

        // 创建测试考试
        Exam exam = new Exam();
        exam.setName("测试考试");
        exam.setDuration(60);
        exam.setTotalScore(100);
        exam.setPassScore(60);
        exam.setDeadline(LocalDateTime.now().plusDays(7));
        exam.setStatus("available");
        examMapper.insert(exam);
        testExamId = exam.getId();
    }

    @Test
    @DisplayName("获取考试列表")
    void testGetExamList() throws Exception {
        mockMvc.perform(get("/api/study/exam/list")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("获取考试详情")
    void testGetExamDetail() throws Exception {
        mockMvc.perform(get("/api/study/exam/" + testExamId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("测试考试"));
    }

    @Test
    @DisplayName("获取考试详情 - 不存在的考试")
    void testGetExamDetailNotFound() throws Exception {
        mockMvc.perform(get("/api/study/exam/99999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("获取考试列表 - 无token")
    void testGetExamListWithoutToken() throws Exception {
        mockMvc.perform(get("/api/study/exam/list"))
                .andExpect(status().isUnauthorized());
    }
}
