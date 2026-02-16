package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("gov_policy")
public class Policy {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String content;
    private String department;
    private String docNumber;
    private LocalDate publishDate;
    private LocalDate effectiveDate;
    private String category;
    private String attachmentUrl;
    private Integer views;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
