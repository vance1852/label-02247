package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.StudyRecord;
import com.oa.service.StudyRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study/record")
@RequiredArgsConstructor
public class StudyRecordController {
    private final StudyRecordService studyRecordService;

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(@RequestAttribute("userId") Long userId) {
        return Result.success(studyRecordService.getStats(userId));
    }

    @GetMapping("/recent")
    public Result<List<StudyRecord>> recent(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        return Result.success(studyRecordService.getRecentRecords(userId, limit));
    }
}
