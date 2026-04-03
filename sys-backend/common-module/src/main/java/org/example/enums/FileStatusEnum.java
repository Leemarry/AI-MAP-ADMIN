package org.example.enums;

import lombok.Getter;

@Getter
public enum FileStatusEnum {
    NORMAL(1, "正常"),
    DELETED(0, "已删除");

    private final Integer code;
    private final String desc;

    FileStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
