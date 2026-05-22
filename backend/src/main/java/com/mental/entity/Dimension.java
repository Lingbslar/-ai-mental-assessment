package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("dimension")
public class Dimension {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scaleId;
    private String name;
    private Integer sortOrder;
}
