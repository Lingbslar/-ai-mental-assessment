package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("scale")
public class Scale {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String description;
    private String instruction;
    private Integer questionCount;
    private Integer dimensionCount;
    private Integer estimatedTime;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
