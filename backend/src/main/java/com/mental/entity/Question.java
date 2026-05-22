package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("question")
public class Question {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scaleId;
    private Long dimensionId;
    private String content;
    private Integer sortOrder;
    private String options;
}
