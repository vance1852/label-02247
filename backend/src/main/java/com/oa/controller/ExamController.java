package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.Exam;
import com.oa.entity.ExamQuestion;
import com.oa.entity.ExamResult;
import com.oa.service.ExamQuestionService;
import com.oa.service.ExamResultService;
import com.oa.service.ExamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;
    private final ExamQuestionService examQuestionService;
    private final ExamResultService examResultService;

    @GetMapping("/list")
    public Result<List<Exam>> list(@RequestAttribute("userId") Long userId) {
        List<Exam> exams = examService.listByUser(userId);
        return Result.success(exams);
    }

    @GetMapping("/{id}")
    public Result<Exam> detail(@PathVariable Long id) {
        Exam exam = examService.getById(id);
        return Result.success(exam);
    }

    @GetMapping("/{id}/questions")
    public Result<List<ExamQuestion>> getQuestions(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        ExamResult result = examResultService.getByExamAndUser(id, userId);
        if (result != null) {
            return Result.error("您已经参加过本次考试");
        }
        List<ExamQuestion> questions = examQuestionService.listByExamId(id);
        questions.forEach(q -> q.setAnswer(null));
        return Result.success(questions);
    }

    @PostMapping("/{id}/submit")
    public Result<ExamResult> submit(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId,
            @RequestBody Map<Long, String> answers) {
        ExamResult result = examResultService.submitExam(id, userId, answers);
        return Result.success(result);
    }

    @GetMapping("/{id}/result")
    public Result<ExamResult> getResult(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        ExamResult result = examResultService.getByExamAndUser(id, userId);
        return Result.success(result);
    }

    @GetMapping("/results")
    public Result<List<ExamResult>> getResults(@RequestAttribute("userId") Long userId) {
        List<ExamResult> results = examResultService.listByUserId(userId);
        return Result.success(results);
    }
}
