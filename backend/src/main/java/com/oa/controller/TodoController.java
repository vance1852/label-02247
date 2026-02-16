package com.oa.controller;

import com.oa.common.PageResult;
import com.oa.common.Result;
import com.oa.entity.Todo;
import com.oa.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/oa/todo")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @GetMapping("/list")
    public Result<PageResult<Todo>> list(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Todo> result = todoService.pageList(userId, keyword, status, page, size);
        return Result.success(result);
    }

    @PostMapping
    public Result<Void> create(@RequestAttribute("userId") Long userId, @Valid @RequestBody Todo todo) {
        todo.setUserId(userId);
        todoService.createTodo(todo);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody Todo todo) {
        todo.setId(id);
        todoService.updateTodo(todo);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return Result.success();
    }
}
