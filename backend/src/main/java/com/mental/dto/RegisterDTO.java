package com.mental.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank private String username;
    @NotBlank @Size(min = 6) private String password;
    private String studentNo;
    private String realName;
    private Integer gender;
    private String college;
    private String grade;
}
