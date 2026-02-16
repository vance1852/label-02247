package com.oa.controller;

import com.oa.common.PageResult;
import com.oa.common.Result;
import com.oa.entity.Notice;
import com.oa.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/oa/notice")
@RequiredArgsConstructor
public class NoticeController {

    private final NoticeService noticeService;

    @GetMapping("/list")
    public Result<PageResult<Notice>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResult<Notice> result = noticeService.pageList(keyword, page, size);
        return Result.success(result);
    }

    @GetMapping("/latest")
    public Result<List<Notice>> latest(@RequestParam(defaultValue = "5") int limit) {
        List<Notice> notices = noticeService.getLatest(limit);
        return Result.success(notices);
    }

    @GetMapping("/{id}")
    public Result<Notice> detail(@PathVariable Long id) {
        Notice notice = noticeService.getDetail(id);
        return Result.success(notice);
    }
}
