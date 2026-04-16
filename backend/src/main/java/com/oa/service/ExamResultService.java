package com.oa.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.Exam;
import com.oa.entity.ExamQuestion;
import com.oa.entity.ExamResult;
import com.oa.mapper.ExamResultMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamResultService extends ServiceImpl<ExamResultMapper, ExamResult> {

    private final ExamQuestionService examQuestionService;
    @Lazy
    private final ExamService examService;
    private final ObjectMapper objectMapper;

    public ExamResult getByExamAndUser(Long examId, Long userId) {
        ExamResult result = lambdaQuery()
                .eq(ExamResult::getExamId, examId)
                .eq(ExamResult::getUserId, userId)
                .one();
        if (result != null) {
            Exam exam = examService.getById(examId);
            if (exam != null) {
                result.setExamName(exam.getName());
            }
        }
        return result;
    }

    public List<ExamResult> listByUserId(Long userId) {
        List<ExamResult> results = lambdaQuery()
                .eq(ExamResult::getUserId, userId)
                .orderByDesc(ExamResult::getSubmitTime)
                .list();
        for (ExamResult result : results) {
            Exam exam = examService.getById(result.getExamId());
            if (exam != null) {
                result.setExamName(exam.getName());
            }
        }
        return results;
    }

    @Transactional
    public ExamResult submitExam(Long examId, Long userId, Map<Long, String> userAnswers) {
        ExamResult existing = getByExamAndUser(examId, userId);
        if (existing != null) {
            throw new RuntimeException("您已经参加过本次考试");
        }

        List<ExamQuestion> questions = examQuestionService.listByExamId(examId);
        int totalScore = 0;

        for (ExamQuestion question : questions) {
            String userAnswer = userAnswers.get(question.getId());
            if (userAnswer != null && userAnswer.equals(question.getAnswer())) {
                totalScore += question.getScore();
            }
        }

        ExamResult result = new ExamResult();
        result.setExamId(examId);
        result.setUserId(userId);
        result.setScore(totalScore);
        try {
            result.setAnswers(objectMapper.writeValueAsString(userAnswers));
        } catch (Exception e) {
            log.error("序列化答案失败", e);
        }
        result.setStatus(1);
        result.setSubmitTime(LocalDateTime.now());
        save(result);

        return result;
    }
}
