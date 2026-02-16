package com.oa.controller;

import com.oa.common.PageResult;
import com.oa.common.Result;
import com.oa.entity.Policy;
import com.oa.service.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gov/policy")
@RequiredArgsConstructor
public class PolicyController {
    private final PolicyService policyService;

    @GetMapping("/list")
    public Result<PageResult<Policy>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(policyService.pageList(keyword, category, page, size));
    }

    @GetMapping("/{id}")
    public Result<Policy> detail(@PathVariable Long id) {
        return Result.success(policyService.getById(id));
    }

    @GetMapping("/categories")
    public Result<List<String>> categories() {
        return Result.success(policyService.listCategories());
    }
}
