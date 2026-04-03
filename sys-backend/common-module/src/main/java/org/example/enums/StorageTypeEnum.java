package org.example.enums;

import lombok.Getter;

@Getter
public enum StorageTypeEnum {
    LOCAL(1, "本地存储"),
    OSS(2, "阿里云OSS"),
    MINIO(3, "MinIO"),
    OTHER(4, "其他");

    private final Integer code;
    private final String desc;

    StorageTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
