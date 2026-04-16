package com.oa.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oa.entity.ExamRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ExamRecordMapper extends BaseMapper<ExamRecord> {
    ExamRecord selectByUserIdAndExamId(@Param("userId") Long userId, @Param("examId") Long examId);
    
    List<ExamRecord> selectByUserId(@Param("userId") Long userId);
}
