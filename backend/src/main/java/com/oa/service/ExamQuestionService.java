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

    public List<ExamQuestion> listByExamId(Long examId) {
        return lambdaQuery()
                .eq(ExamQuestion::getExamId, examId)
                .orderByAsc(ExamQuestion::getSortOrder)
                .orderByAsc(ExamQuestion::getId)
                .list();
    }
}
