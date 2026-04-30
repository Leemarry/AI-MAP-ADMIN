package org.example.enums;

import lombok.Getter;

/**
 * 菜单状态枚举
 */
@Getter
public enum MenuStatusEnum {
    DISABLED(0, "禁用"),
    NORMAL(1, "正常");

    private final Integer code;
    private final String desc;

    MenuStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
