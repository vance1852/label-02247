package com.oa.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.Exam;
import com.oa.entity.ExamResult;
import com.oa.mapper.ExamMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExamService extends ServiceImpl<ExamMapper, Exam> {

    private final ExamResultService examResultService;

    public List<Exam> listAll() {
        return list();
    }

    public List<Exam> listByUser(Long userId) {
        List<Exam> exams = list();
        for (Exam exam : exams) {
            ExamResult result = examResultService.getByExamAndUser(exam.getId(), userId);
            if (result != null) {
                exam.setStatus("completed");
                exam.setScore(result.getScore());
            }
        }
        return exams;
    }

    public long countPending() {
        return lambdaQuery()
                .eq(Exam::getStatus, "available")
                .count();
    }
}
