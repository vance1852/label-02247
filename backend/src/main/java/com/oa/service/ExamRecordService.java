package com.oa.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.ExamRecord;
import com.oa.mapper.ExamRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ExamRecordService extends ServiceImpl<ExamRecordMapper, ExamRecord> {

    public ExamRecord getByExamAndUser(Long examId, Long userId) {
        return lambdaQuery()
                .eq(ExamRecord::getExamId, examId)
                .eq(ExamRecord::getUserId, userId)
                .one();
    }

    public List<ExamRecord> listByUserId(Long userId) {
        return lambdaQuery()
                .eq(ExamRecord::getUserId, userId)
                .eq(ExamRecord::getStatus, "submitted")
                .orderByDesc(ExamRecord::getSubmitTime)
                .list();
    }
}
