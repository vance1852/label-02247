package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.Exam;
import com.oa.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/study/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;

    @GetMapping("/list")
    public Result<List<Exam>> list() {
        List<Exam> exams = examService.listAll();
        return Result.success(exams);
    }

    @GetMapping("/{id}")
    public Result<Exam> detail(@PathVariable Long id) {
        Exam exam = examService.getById(id);
        return Result.success(exam);
    }
}
