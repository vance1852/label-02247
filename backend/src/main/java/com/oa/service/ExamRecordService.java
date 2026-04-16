package com.oa.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oa.entity.Exam;
import com.oa.entity.ExamQuestion;
import com.oa.entity.ExamRecord;
import com.oa.mapper.ExamRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamRecordService extends ServiceImpl<ExamRecordMapper, ExamRecord> {

    private final ObjectMapper objectMapper;
    private final ExamQuestionService examQuestionService;
    private final ExamService examService;

    public ExamRecord getRecordByUserIdAndExamId(Long userId, Long examId) {
        return baseMapper.selectByUserIdAndExamId(userId, examId);
    }

    public ExamRecord startExam(Long userId, Long examId) {
        ExamRecord existingRecord = getRecordByUserIdAndExamId(userId, examId);
        if (existingRecord != null) {
            return existingRecord;
        }

        Exam exam = examService.getById(examId);
        if (exam == null) {
            throw new RuntimeException("考试不存在");
        }

        ExamRecord record = new ExamRecord();
        record.setUserId(userId);
        record.setExamId(examId);
        record.setStartTime(LocalDateTime.now());
        record.setStatus("in_progress");
        save(record);

        return record;
    }

    public ExamRecord submitExam(Long userId, Long examId, Map<Long, String> answers, boolean isTimeout) {
        ExamRecord record = getRecordByUserIdAndExamId(userId, examId);
        if (record == null) {
            throw new RuntimeException("考试记录不存在");
        }
        if ("submitted".equals(record.getStatus())) {
            throw new RuntimeException("考试已提交，请勿重复提交");
        }

        List<ExamQuestion> questions = examQuestionService.getQuestionsByExamId(examId);
        int totalScore = 0;

        for (ExamQuestion question : questions) {
            String userAnswer = answers.get(question.getId());
            if (userAnswer != null && userAnswer.equals(question.getAnswer())) {
                totalScore += question.getScore();
            }
        }

        Exam exam = examService.getById(examId);
        record.setScore(totalScore);
        record.setIsPassed(totalScore >= exam.getPassScore() ? 1 : 0);
        try {
            record.setAnswers(objectMapper.writeValueAsString(answers));
        } catch (Exception e) {
            log.error("序列化答案失败", e);
        }
        record.setSubmitTime(LocalDateTime.now());
        record.setStatus(isTimeout ? "timeout" : "submitted");
        updateById(record);

        return record;
    }

    public List<ExamRecord> getRecordsByUserId(Long userId) {
        return baseMapper.selectByUserId(userId);
    }
}
