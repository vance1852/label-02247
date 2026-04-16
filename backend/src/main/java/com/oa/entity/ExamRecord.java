package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("study_exam_record")
public class ExamRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long examId;
    private Long userId;
    private String answers;
    private Integer score;
    private Integer totalScore;
    private Integer passScore;
    private Integer isPassed;
    private LocalDateTime startTime;
    private LocalDateTime submitTime;
    private Integer duration;
    private String status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String examName;
    @TableField(exist = false)
    private String userName;
}
