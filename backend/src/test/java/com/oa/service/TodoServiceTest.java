package com.oa.service;

import com.oa.common.PageResult;
import com.oa.entity.Todo;
import com.oa.mapper.TodoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("待办服务测试")
class TodoServiceTest {

    @Autowired
    private TodoService todoService;

    @Autowired
    private TodoMapper todoMapper;

    private Long testUserId = 1L;

    @BeforeEach
    void setUp() {
        // 创建测试数据
        Todo todo = new Todo();
        todo.setUserId(testUserId);
        todo.setTitle("服务测试待办");
        todo.setContent("测试内容");
        todo.setPriority("高");
        todo.setStatus("pending");
        todo.setDeadline(LocalDate.now().plusDays(7));
        todoMapper.insert(todo);
    }

    @Test
    @DisplayName("分页查询待办列表")
    void testPageList() {
        PageResult<Todo> result = todoService.pageList(testUserId, null, null, 1, 10);
        
        assertNotNull(result);
        assertNotNull(result.getRecords());
        assertTrue(result.getTotal() >= 0);
    }

    @Test
    @DisplayName("分页查询 - 带关键字")
    void testPageListWithKeyword() {
        PageResult<Todo> result = todoService.pageList(testUserId, "服务测试", null, 1, 10);
        
        assertNotNull(result);
        assertTrue(result.getRecords().stream()
            .allMatch(t -> t.getTitle().contains("服务测试")));
    }

    @Test
    @DisplayName("分页查询 - 按状态筛选")
    void testPageListWithStatus() {
        PageResult<Todo> result = todoService.pageList(testUserId, null, "pending", 1, 10);
        
        assertNotNull(result);
        assertTrue(result.getRecords().stream()
            .allMatch(t -> "pending".equals(t.getStatus())));
    }

    @Test
    @DisplayName("创建待办")
    void testCreateTodo() {
        Todo todo = new Todo();
        todo.setUserId(testUserId);
        todo.setTitle("新建待办测试");
        todo.setStatus("pending");
        
        todoService.createTodo(todo);
        
        assertNotNull(todo.getId());
    }

    @Test
    @DisplayName("更新待办")
    void testUpdateTodo() {
        // 先创建
        Todo todo = new Todo();
        todo.setUserId(testUserId);
        todo.setTitle("待更新的待办");
        todo.setStatus("pending");
        todoMapper.insert(todo);
        
        // 更新
        todo.setTitle("已更新的标题");
        todo.setStatus("processing");
        todoService.updateTodo(todo);
        
        // 验证
        Todo updated = todoMapper.selectById(todo.getId());
        assertEquals("已更新的标题", updated.getTitle());
        assertEquals("processing", updated.getStatus());
    }

    @Test
    @DisplayName("删除待办")
    void testDeleteTodo() {
        // 先创建
        Todo todo = new Todo();
        todo.setUserId(testUserId);
        todo.setTitle("待删除的待办");
        todo.setStatus("pending");
        todoMapper.insert(todo);
        
        // 删除
        todoService.deleteTodo(todo.getId());
        
        // 验证（逻辑删除）
        Todo deleted = todoMapper.selectById(todo.getId());
        assertNull(deleted); // 逻辑删除后查不到
    }

    @Test
    @DisplayName("统计待处理数量")
    void testCountPending() {
        long count = todoService.countPending(testUserId);
        assertTrue(count >= 0);
    }
}
