package org.example.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 本地存储配置属性类
 * 从 application.yml 中读取 upload 前缀的配置
 * 
 * 配置示例（application.yml）：
 * upload:
 *   path: E:/Amireux/Music/uploadData
 * 
 * 使用方式：
 * - 通过 @Autowired 注入后直接使用
 * - storageProperties.getPath() 获取配置的上传路径
 */
@Data
@Component
@ConfigurationProperties(prefix = "upload")
public class StorageProperties {
    
    /**
     * 本地文件存储根路径
     * 
     * 配置项：upload.path
     * 示例值：E:/Amireux/Music/uploadData
     * 
     * 用途：
     * - 所有上传的文件都存储在此路径下
     * - 按日期（yyyy/MM/dd）组织子目录
     */
    private String path;
}
