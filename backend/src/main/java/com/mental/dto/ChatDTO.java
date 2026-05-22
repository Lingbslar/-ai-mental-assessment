package com.mental.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ChatDTO {
    private String message;
    private List<Map<String, String>> history;
}
