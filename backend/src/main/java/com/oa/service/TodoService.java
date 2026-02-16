package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.common.PageResult;
import com.oa.entity.Todo;
import com.oa.mapper.TodoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
public class TodoService extends ServiceImpl<TodoMapper, Todo> {

    public PageResult<Todo> pageList(Long userId, String keyword, String status, int page, int size) {
        LambdaQueryWrapper<Todo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Todo::getUserId, userId);
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Todo::getTitle, keyword);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Todo::getStatus, status);
        }
        wrapper.orderByDesc(Todo::getCreateTime);

        Page<Todo> pageResult = page(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, size);
    }

    public void createTodo(Todo todo) {
        save(todo);
        log.info("创建待办事项: {}", todo.getTitle());
    }

    public void updateTodo(Todo todo) {
        updateById(todo);
        log.info("更新待办事项: id={}", todo.getId());
    }

    public void deleteTodo(Long id) {
        removeById(id);
        log.info("删除待办事项: id={}", id);
    }

    public long countPending(Long userId) {
        return lambdaQuery()
                .eq(Todo::getUserId, userId)
                .ne(Todo::getStatus, "done")
                .count();
    }
}
