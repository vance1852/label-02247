package com.oa.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.ExamQuestion;
import com.oa.mapper.ExamQuestionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
public class ExamQuestionService extends ServiceImpl<ExamQuestionMapper, ExamQuestion> {

    public List<ExamQuestion> getQuestionsByExamId(Long examId) {
        return baseMapper.selectByExamId(examId);
    }

    public void batchSaveQuestions(Long examId, List<ExamQuestion> questions) {
        questions.forEach(question -> {
            question.setExamId(examId);
            save(question);
        });
    }
}
