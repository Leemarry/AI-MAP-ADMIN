package org.example.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDetailVO {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Long avatar;
    private String avatarUrl;
    private Integer gender;
    private Integer userType;
    private Integer status;
    private LocalDateTime createdAt;
}
