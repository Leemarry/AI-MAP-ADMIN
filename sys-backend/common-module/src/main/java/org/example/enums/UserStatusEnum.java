package org.example.enums;

import lombok.Getter;

@Getter
public enum UserStatusEnum {
    NORMAL(1, "正常"),
    DISABLED(0, "禁用"),
    INACTIVE(2, "未激活");

    private final Integer code;
    private final String desc;

    UserStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
