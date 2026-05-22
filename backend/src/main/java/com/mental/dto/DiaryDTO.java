package com.mental.dto;

import lombok.Data;

@Data
public class DiaryDTO {
    private String title;
    private String content;
    private String type;
    private Boolean useAi;
    private String mediaBase64;
}
