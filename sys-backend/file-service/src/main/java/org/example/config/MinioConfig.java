package org.example.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO 配置类
 * 从 application.yml 中读取 minio 前缀的配置
 * 并创建 MinioClient Bean 供其他组件使用
 * 
 * 配置示例（application.yml）：
 * minio:
 *   endpoint: http://localhost:9000
 *   accessKey: minioadmin
 *   secretKey: minioadmin
 *   bucketName: file-bucket
 * 
 * 使用方式：
 * - 直接 @Autowired 注入 MinioClient
 * - 或者 @Autowired 注入 MinioConfig 获取配置参数
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {
    
    /**
     * MinIO 服务端点地址
     * 
     * 配置项：minio.endpoint
     * 示例值：http://localhost:9000
     * 
     * 说明：
     * - MinIO 服务的 HTTP 访问地址
     * - 包含协议（http/https）、主机和端口
     */
    private String endpoint;
    
    /**
     * MinIO 访问密钥（Access Key）
     * 
     * 配置项：minio.accessKey
     * 示例值：minioadmin
     * 
     * 说明：
     * - 相当于用户名
     * - 用于身份认证
     */
    private String accessKey;
    
    /**
     * MinIO 秘密密钥（Secret Key）
     * 
     * 配置项：minio.secretKey
     * 示例值：minioadmin
     * 
     * 说明：
     * - 相当于密码
     * - 与 accessKey 配合使用
     * - 请妥善保管，不要泄露
     */
    private String secretKey;
    
    /**
     * MinIO 存储桶名称（Bucket Name）
     * 
     * 配置项：minio.bucketName
     * 示例值：file-bucket
     * 
     * 说明：
     * - 所有文件都存储在此 Bucket 中
     * - 如果 Bucket 不存在，会自动创建
     */
    private String bucketName;

    /**
     * 创建 MinioClient Bean
     * 
     * @return 配置好的 MinioClient 实例
     * 
     * 功能说明：
     * - 使用配置的 endpoint、accessKey、secretKey 创建客户端
     * - 该 Bean 可以通过 @Autowired 注入到其他 Service 中使用
     * - 是与 MinIO 交互的核心客户端
     */
    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
