package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.ServiceGuide;
import com.oa.service.ServiceGuideService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gov/guide")
@RequiredArgsConstructor
public class ServiceGuideController {
    private final ServiceGuideService serviceGuideService;

    @GetMapping("/list")
    public Result<List<ServiceGuide>> list(@RequestParam(required = false) String category) {
        if (category != null && !category.isEmpty()) {
            return Result.success(serviceGuideService.listByCategory(category));
        }
        return Result.success(serviceGuideService.listAll());
    }

    @GetMapping("/categories")
    public Result<Map<String, Long>> categories() {
        return Result.success(serviceGuideService.countByCategory());
    }

    @GetMapping("/{id}")
    public Result<ServiceGuide> detail(@PathVariable Long id) {
        return Result.success(serviceGuideService.getById(id));
    }
}
