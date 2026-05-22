package com.mental.dto;

import lombok.Data;
import java.util.List;

@Data
public class SubmitScaleDTO {
    private Long scaleId;
    private List<AnswerItem> answers;

    @Data
    public static class AnswerItem {
        private Long questionId;
        private Integer score;
    }
}
