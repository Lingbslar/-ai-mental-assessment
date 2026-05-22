package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("scale_record")
public class ScaleRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long scaleId;
    private Double totalScore;
    private Integer level;
    private String dimensionScores;
    private String answers;
    private String aiInterpretation;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
