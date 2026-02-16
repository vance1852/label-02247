package com.oa.controller;

import com.oa.common.PageResult;
import com.oa.common.Result;
import com.oa.entity.Application;
import com.oa.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gov/application")
@RequiredArgsConstructor
public class ApplicationController {
    private final ApplicationService applicationService;

    @GetMapping("/list")
    public Result<PageResult<Application>> list(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(applicationService.pageList(userId, status, page, size));
    }

    @PostMapping
    public Result<Void> create(@RequestAttribute("userId") Long userId, @RequestBody Application application) {
        application.setUserId(userId);
        applicationService.create(application);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<Application> detail(@PathVariable Long id) {
        return Result.success(applicationService.getById(id));
    }

    @DeleteMapping("/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        applicationService.cancel(id);
        return Result.success();
    }
}
