package com.mental.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("music_recommend")
public class MusicRecommend {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String mood;
    private String sentiment;
    private String recommendations;
    private String playlistTheme;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
