package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.Exam;
import com.oa.entity.ExamQuestion;
import com.oa.entity.ExamRecord;
import com.oa.service.ExamQuestionService;
import com.oa.service.ExamRecordService;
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
    private final ExamRecordService examRecordService;

    @GetMapping("/list")
    public Result<List<Exam>> list(@RequestAttribute("userId") Long userId) {
        List<Exam> exams = examService.listAll();
        exams.forEach(exam -> {
            ExamRecord record = examRecordService.getRecordByUserIdAndExamId(userId, exam.getId());
            if (record != null && "submitted".equals(record.getStatus())) {
                exam.setStatus("completed");
                exam.setScore(record.getScore());
            }
        });
        return Result.success(exams);
    }

    @GetMapping("/{id}")
    public Result<Exam> detail(@PathVariable Long id) {
        Exam exam = examService.getById(id);
        return Result.success(exam);
    }

    @PostMapping("/{examId}/questions")
    public Result<Void> addQuestions(@PathVariable Long examId, @RequestBody List<ExamQuestion> questions) {
        examQuestionService.batchSaveQuestions(examId, questions);
        return Result.success();
    }

    @GetMapping("/{examId}/questions")
    public Result<List<ExamQuestion>> getQuestions(@PathVariable Long examId, @RequestAttribute("userId") Long userId) {
        List<ExamQuestion> questions = examQuestionService.getQuestionsByExamId(examId);
        ExamRecord record = examRecordService.getRecordByUserIdAndExamId(userId, examId);
        // 只有用户已经提交了考试才返回正确答案
        if (record == null || !"submitted".equals(record.getStatus())) {
            questions.forEach(question -> question.setAnswer(null));
        }
        return Result.success(questions);
    }

    @PostMapping("/{examId}/start")
    public Result<ExamRecord> startExam(@PathVariable Long examId, @RequestAttribute("userId") Long userId) {
        ExamRecord record = examRecordService.startExam(userId, examId);
        return Result.success(record);
    }

    @PostMapping("/{examId}/submit")
    public Result<ExamRecord> submitExam(
            @PathVariable Long examId,
            @RequestAttribute("userId") Long userId,
            @RequestBody Map<String, Object> request) {
        Map<Long, String> answers = (Map<Long, String>) request.get("answers");
        boolean isTimeout = Boolean.TRUE.equals(request.get("isTimeout"));
        ExamRecord record = examRecordService.submitExam(userId, examId, answers, isTimeout);
        return Result.success(record);
    }

    @GetMapping("/{examId}/record")
    public Result<ExamRecord> getExamRecord(@PathVariable Long examId, @RequestAttribute("userId") Long userId) {
        ExamRecord record = examRecordService.getRecordByUserIdAndExamId(userId, examId);
        return Result.success(record);
    }

    @GetMapping("/records")
    public Result<List<ExamRecord>> getMyRecords(@RequestAttribute("userId") Long userId) {
        List<ExamRecord> records = examRecordService.getRecordsByUserId(userId);
        return Result.success(records);
    }
}
