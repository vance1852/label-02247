package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("study_exam_record")
public class ExamRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long examId;
    private Integer score;
    private Integer isPassed;
    private String answers;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    private String status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String examName;

    @TableField(exist = false)
    private Integer duration;
}
