package com.oa.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.Exam;
import com.oa.mapper.ExamMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ExamService extends ServiceImpl<ExamMapper, Exam> {

    public List<Exam> listAll() {
        return list();
    }

    public long countPending() {
        return lambdaQuery()
                .eq(Exam::getStatus, "available")
                .count();
    }
}
