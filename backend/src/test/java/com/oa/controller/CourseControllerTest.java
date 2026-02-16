package com.oa.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.Course;
import com.oa.mapper.CourseMapper;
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

import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("课程接口测试")
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseMapper courseMapper;

    private String token;
    private Long testCourseId;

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

        // 创建测试课程
        Course course = new Course();
        course.setTitle("测试课程");
        course.setDescription("测试课程描述");
        course.setDuration("2小时");
        course.setCategory("测试");
        course.setStudents(100);
        courseMapper.insert(course);
        testCourseId = course.getId();
    }

    @Test
    @DisplayName("获取课程列表")
    void testGetCourseList() throws Exception {
        mockMvc.perform(get("/api/study/course/list")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("获取课程详情")
    void testGetCourseDetail() throws Exception {
        mockMvc.perform(get("/api/study/course/" + testCourseId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("测试课程"));
    }

    @Test
    @DisplayName("获取课程详情 - 不存在的课程")
    void testGetCourseDetailNotFound() throws Exception {
        mockMvc.perform(get("/api/study/course/99999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    @DisplayName("获取课程列表 - 无token")
    void testGetCourseListWithoutToken() throws Exception {
        mockMvc.perform(get("/api/study/course/list"))
                .andExpect(status().isUnauthorized());
    }
}
