package com.mental.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserVO {
    private Long id;
    private String username;
    private String studentNo;
    private String realName;
    private Integer gender;
    private String college;
    private String grade;
    private String email;
    private String phone;
    private String avatar;
    private Integer role;
    private Integer status;
}
