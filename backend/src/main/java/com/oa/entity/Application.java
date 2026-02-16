package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("gov_application")
public class Application {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String code;
    private String type;
    private String title;
    private String description;
    private String attachmentUrl;
    private String status;
    private Long reviewerId;
    private LocalDateTime reviewTime;
    private String reviewComment;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String typeName;
    @TableField(exist = false)
    private String statusText;

    public String getTypeName() {
        if (type == null) return "";
        return switch (type) {
            case "leave" -> "请假申请";
            case "expense" -> "费用报销";
            case "purchase" -> "采购申请";
            case "travel" -> "出差申请";
            default -> type;
        };
    }

    public String getStatusText() {
        if (status == null) return "";
        return switch (status) {
            case "pending" -> "审批中";
            case "approved" -> "已通过";
            case "rejected" -> "已驳回";
            default -> status;
        };
    }
}
