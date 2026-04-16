package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("study_exam_question")
public class ExamQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long examId;
    private String type;
    private String content;
    private String options;
    private String answer;
    private Integer score;
    private Integer sortOrder;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String typeText;
    @TableField(exist = false)
    private String userAnswer;

    public String getTypeText() {
        if (type == null) return "";
        return switch (type) {
            case "single" -> "单选题";
            case "multiple" -> "多选题";
            case "judge" -> "判断题";
            default -> type;
        };
    }
}
