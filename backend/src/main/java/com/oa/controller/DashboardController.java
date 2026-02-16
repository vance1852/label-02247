package com.oa.controller;

import com.oa.common.Result;
import com.oa.service.CourseService;
import com.oa.service.ExamService;
import com.oa.service.NoticeService;
import com.oa.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final TodoService todoService;
    private final NoticeService noticeService;
    private final CourseService courseService;
    private final ExamService examService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(@RequestAttribute("userId") Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("todoCount", todoService.countPending(userId));
        stats.put("noticeCount", noticeService.countUnread());
        stats.put("courseCount", courseService.countInProgress(userId));
        stats.put("examCount", examService.countPending());
        return Result.success(stats);
    }
}
