package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("meditation")
public class Meditation {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String moodBefore;
    private Integer duration;
    private String script;
    private String theme;
    private Integer completed;
    private String moodAfter;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
