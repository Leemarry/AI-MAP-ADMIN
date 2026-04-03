package org.example.enums;

import lombok.Getter;

@Getter
public enum UserTypeEnum {
    NORMAL(1, "普通用户"),
    ADMIN(2, "管理员"),
    SUPER_ADMIN(9, "超级管理员");

    private final Integer code;
    private final String desc;

    UserTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
