package com.sdcp.module.auth.dto;

import lombok.Data;

@Data
public class UserInfoDTO {
    private Long userId;
    private String username;
    private String phone;
    private String email;
    private String avatar;
    private String role;
}
