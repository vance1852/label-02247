package com.oa.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.Todo;
import com.oa.entity.User;
import com.oa.mapper.TodoMapper;
import com.oa.mapper.UserMapper;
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

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("待办事项接口测试")
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TodoMapper todoMapper;

    private String token;
    private Long testTodoId;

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

        // 创建测试待办
        Todo todo = new Todo();
        todo.setUserId(1L);
        todo.setTitle("测试待办事项");
        todo.setContent("测试内容");
        todo.setPriority("高");
        todo.setStatus("pending");
        todo.setDeadline(LocalDate.now().plusDays(7));
        todoMapper.insert(todo);
        testTodoId = todo.getId();
    }

    @Test
    @DisplayName("获取待办列表")
    void testGetTodoList() throws Exception {
        mockMvc.perform(get("/api/oa/todo/list")
                .header("Authorization", "Bearer " + token)
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    @DisplayName("获取待办列表 - 带关键字搜索")
    void testGetTodoListWithKeyword() throws Exception {
        mockMvc.perform(get("/api/oa/todo/list")
                .header("Authorization", "Bearer " + token)
                .param("keyword", "测试")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("获取待办列表 - 按状态筛选")
    void testGetTodoListWithStatus() throws Exception {
        mockMvc.perform(get("/api/oa/todo/list")
                .header("Authorization", "Bearer " + token)
                .param("status", "pending")
                .param("page", "1")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("创建待办事项")
    void testCreateTodo() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("title", "新建待办测试");
        request.put("content", "待办内容");
        request.put("priority", "中");
        request.put("deadline", LocalDate.now().plusDays(3).toString());

        mockMvc.perform(post("/api/oa/todo")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("更新待办事项")
    void testUpdateTodo() throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("title", "更新后的标题");
        request.put("status", "processing");

        mockMvc.perform(put("/api/oa/todo/" + testTodoId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("删除待办事项")
    void testDeleteTodo() throws Exception {
        // 先创建一个用于删除的待办
        Todo todo = new Todo();
        todo.setUserId(1L);
        todo.setTitle("待删除的待办");
        todo.setStatus("pending");
        todoMapper.insert(todo);

        mockMvc.perform(delete("/api/oa/todo/" + todo.getId())
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("获取待办列表 - 无token")
    void testGetTodoListWithoutToken() throws Exception {
        mockMvc.perform(get("/api/oa/todo/list"))
                .andExpect(status().isUnauthorized());
    }
}
