package org.example.enums;

import lombok.Getter;

/**
 * 公司状态枚举
 */
@Getter
public enum CompanyStatusEnum {
    DISABLED(0, "禁用"),
    NORMAL(1, "正常");

    private final Integer code;
    private final String desc;

    CompanyStatusEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
