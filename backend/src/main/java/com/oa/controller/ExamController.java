package com.oa.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.common.Result;
import com.oa.entity.Exam;
import com.oa.entity.ExamQuestion;
import com.oa.entity.ExamRecord;
import com.oa.service.ExamQuestionService;
import com.oa.service.ExamRecordService;
import com.oa.service.ExamService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/study/exam")
@RequiredArgsConstructor
public class ExamController {

    private final ExamService examService;
    private final ExamQuestionService examQuestionService;
    private final ExamRecordService examRecordService;
    private final ObjectMapper objectMapper;

    @GetMapping("/list")
    public Result<List<Exam>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Exam> exams = examService.listAll();
        
        for (Exam exam : exams) {
            ExamRecord record = examRecordService.getByExamAndUser(exam.getId(), userId);
            if (record != null && "submitted".equals(record.getStatus())) {
                exam.setStatus("completed");
                exam.setScore(record.getScore());
            }
        }
        
        return Result.success(exams);
    }

    @GetMapping("/{id}")
    public Result<Exam> detail(@PathVariable Long id) {
        Exam exam = examService.getById(id);
        return Result.success(exam);
    }

    @GetMapping("/{id}/questions")
    public Result<List<ExamQuestion>> getQuestions(@PathVariable Long id) {
        List<ExamQuestion> questions = examQuestionService.listByExamId(id);
        for (ExamQuestion question : questions) {
            question.setAnswer(null);
        }
        return Result.success(questions);
    }

    @GetMapping("/{id}/questions/all")
    public Result<List<ExamQuestion>> getAllQuestions(@PathVariable Long id) {
        List<ExamQuestion> questions = examQuestionService.listByExamId(id);
        return Result.success(questions);
    }

    @PostMapping("/question")
    public Result<ExamQuestion> addQuestion(@RequestBody ExamQuestion question) {
        examQuestionService.save(question);
        return Result.success(question);
    }

    @PutMapping("/question/{id}")
    public Result<ExamQuestion> updateQuestion(@PathVariable Long id, @RequestBody ExamQuestion question) {
        question.setId(id);
        examQuestionService.updateById(question);
        return Result.success(question);
    }

    @DeleteMapping("/question/{id}")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        examQuestionService.removeById(id);
        return Result.success();
    }

    @PostMapping("/{id}/start")
    @Transactional
    public Result<Map<String, Object>> startExam(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        ExamRecord existingRecord = examRecordService.getByExamAndUser(id, userId);
        if (existingRecord != null && "submitted".equals(existingRecord.getStatus())) {
            return Result.error("您已经参加过这场考试了");
        }

        Exam exam = examService.getById(id);
        if (exam == null) {
            return Result.error("考试不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (exam.getDeadline() != null && now.isAfter(exam.getDeadline())) {
            return Result.error("考试已截止");
        }

        ExamRecord record;
        if (existingRecord != null) {
            record = existingRecord;
        } else {
            record = new ExamRecord();
            record.setExamId(id);
            record.setUserId(userId);
            record.setTotalScore(exam.getTotalScore());
            record.setPassScore(exam.getPassScore());
        }
        
        record.setStartTime(now);
        record.setStatus("pending");
        examRecordService.saveOrUpdate(record);

        List<ExamQuestion> questions = examQuestionService.listByExamId(id);
        for (ExamQuestion question : questions) {
            question.setAnswer(null);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("recordId", record.getId());
        data.put("exam", exam);
        data.put("questions", questions);
        
        return Result.success(data);
    }

    @PostMapping("/{id}/submit")
    @Transactional
    public Result<ExamRecord> submitExam(@PathVariable Long id, @RequestBody Map<String, String> answers, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        ExamRecord record = examRecordService.getByExamAndUser(id, userId);
        if (record == null) {
            return Result.error("考试记录不存在");
        }
        if ("submitted".equals(record.getStatus())) {
            return Result.error("您已经提交过这场考试了");
        }

        Exam exam = examService.getById(id);
        List<ExamQuestion> questions = examQuestionService.listByExamId(id);

        int totalScore = 0;
        
        try {
            String answersJson = objectMapper.writeValueAsString(answers);
            record.setAnswers(answersJson);

            for (ExamQuestion question : questions) {
                String userAnswer = answers.get("q_" + question.getId());
                String correctAnswer = question.getAnswer();
                
                if (userAnswer != null && userAnswer.equals(correctAnswer)) {
                    totalScore += question.getScore();
                }
            }
        } catch (Exception e) {
            log.error("判分出错", e);
        }

        LocalDateTime submitTime = LocalDateTime.now();
        int duration = (int) Duration.between(record.getStartTime(), submitTime).getSeconds();
        
        record.setScore(totalScore);
        record.setIsPassed(totalScore >= record.getPassScore() ? 1 : 0);
        record.setSubmitTime(submitTime);
        record.setDuration(duration);
        record.setStatus("submitted");
        
        examRecordService.updateById(record);
        
        return Result.success(record);
    }

    @GetMapping("/{id}/record")
    public Result<ExamRecord> getRecord(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        ExamRecord record = examRecordService.getByExamAndUser(id, userId);
        return Result.success(record);
    }

    @GetMapping("/{id}/result")
    public Result<Map<String, Object>> getResult(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        ExamRecord record = examRecordService.getByExamAndUser(id, userId);
        if (record == null || !"submitted".equals(record.getStatus())) {
            return Result.error("考试结果不存在");
        }

        Exam exam = examService.getById(id);
        List<ExamQuestion> questions = examQuestionService.listByExamId(id);

        Map<String, String> userAnswers = new HashMap<>();
        try {
            if (record.getAnswers() != null) {
                userAnswers = objectMapper.readValue(record.getAnswers(), new TypeReference<Map<String, String>>() {});
            }
        } catch (Exception e) {
            log.error("解析答案出错", e);
        }

        for (ExamQuestion question : questions) {
            question.setUserAnswer(userAnswers.get("q_" + question.getId()));
        }

        Map<String, Object> data = new HashMap<>();
        data.put("record", record);
        data.put("exam", exam);
        data.put("questions", questions);
        
        return Result.success(data);
    }

    @GetMapping("/records")
    public Result<List<ExamRecord>> getRecords(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<ExamRecord> records = examRecordService.listByUserId(userId);
        
        for (ExamRecord record : records) {
            Exam exam = examService.getById(record.getExamId());
            if (exam != null) {
                record.setExamName(exam.getName());
            }
        }
        
        return Result.success(records);
    }
}
