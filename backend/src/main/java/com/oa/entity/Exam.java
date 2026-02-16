package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("study_exam")
public class Exam {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private Integer duration;
    private Integer totalScore;
    private Integer passScore;
    private LocalDateTime deadline;
    private String status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String statusText;
    @TableField(exist = false)
    private Integer score;

    public String getStatusText() {
        if (status == null) return "";
        return switch (status) {
            case "available" -> "可参加";
            case "completed" -> "已完成";
            case "upcoming" -> "未开始";
            default -> status;
        };
    }
}
