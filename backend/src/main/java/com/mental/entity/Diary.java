package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("diary")
public class Diary {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;
    private String title;
    private String content;
    private String mediaUrl;
    private String sentiment;
    private Double sentimentScore;
    private String emotionType;
    private String keywords;
    private String aiAnalysis;
    private String suggestion;
    private Integer isPublic;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
