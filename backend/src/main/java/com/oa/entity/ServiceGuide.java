package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("gov_service_guide")
public class ServiceGuide {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String category;
    private String description;
    private String process;
    private String materials;
    private String timeLimit;
    private String department;
    private String contact;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
