package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("oa_todo")
public class Todo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String priority;
    private String status;
    private LocalDate deadline;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String statusText;

    public String getStatusText() {
        if (status == null) return "";
        return switch (status) {
            case "pending" -> "待处理";
            case "processing" -> "进行中";
            case "done" -> "已完成";
            default -> status;
        };
    }
}
