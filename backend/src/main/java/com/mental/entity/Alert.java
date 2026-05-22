package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("alert")
public class Alert {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String sourceType;
    private Long sourceId;
    private Integer riskLevel;
    private String reason;
    private Integer status;
    private Long handlerId;
    private String handleNote;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
