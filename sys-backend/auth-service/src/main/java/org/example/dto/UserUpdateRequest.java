package org.example.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String nickname;
    private String email;
    private String phone;
    private Integer gender;
    private Integer userType;
    private Integer status;
    private Long avatar;
}
