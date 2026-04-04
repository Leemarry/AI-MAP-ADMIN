package org.example.dto;

import lombok.Data;

@Data
public class UserPageRequest {
    private Integer page = 1;
    private Integer size = 10;
    private String username;
    private String nickname;
    private Integer status;
    private Integer gender;
    private Integer userType;
}
