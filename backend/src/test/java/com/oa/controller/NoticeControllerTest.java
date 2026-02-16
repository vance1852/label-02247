package com.oa.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.Notice;
import com.oa.mapper.NoticeMapper;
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
@DisplayName("公告通知接口测试")
class NoticeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NoticeMapper noticeMapper;

    private String token;
    private Long testNoticeId;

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

        // 创建测试公告
        Notice notice = new Notice();
        notice.setTitle("测试公告标题");
        notice.setContent("测试公告内容");
        notice.setAuthor("测试作者");
        notice.setDepartment("测试部门");
        notice.setIsTop(0);
        notice.setViews(0);
        noticeMapper.insert(notice);
        testNoticeId = notice.getId();
    }

    @Test
    @DisplayName("获取公告列表")
    void testGetNoticeList() throws Exception {
        mockMvc.perform(get("/api/oa/notice/list")
                .header("Authorization", "Bearer " + token)
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    @DisplayName("获取公告列表 - 带关键字搜索")
    void testGetNoticeListWithKeyword() throws Exception {
        mockMvc.perform(get("/api/oa/notice/list")
                .header("Authorization", "Bearer " + token)
                .param("keyword", "测试")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("获取最新公告")
    void testGetLatestNotices() throws Exception {
        mockMvc.perform(get("/api/oa/notice/latest")
                .header("Authorization", "Bearer " + token)
                .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @DisplayName("获取公告详情")
    void testGetNoticeDetail() throws Exception {
        mockMvc.perform(get("/api/oa/notice/" + testNoticeId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("测试公告标题"));
    }

    @Test
    @DisplayName("获取公告详情 - 阅读次数增加")
    void testNoticeViewsIncrement() throws Exception {
        // 获取初始阅读次数
        Notice before = noticeMapper.selectById(testNoticeId);
        int initialViews = before.getViews();

        // 访问详情
        mockMvc.perform(get("/api/oa/notice/" + testNoticeId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // 验证阅读次数增加
        Notice after = noticeMapper.selectById(testNoticeId);
        assert after.getViews() == initialViews + 1;
    }

    @Test
    @DisplayName("获取公告详情 - 不存在的公告")
    void testGetNoticeDetailNotFound() throws Exception {
        mockMvc.perform(get("/api/oa/notice/99999")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
