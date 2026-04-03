package org.example.service;

import io.minio.*;
import io.minio.http.Method;
import org.example.config.MinioConfig;
import org.example.util.FileUtil;
import org.example.util.ImageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * MinIO 对象存储服务
 * 提供文件的 MinIO 存储、删除、获取、预览链接生成等功能
 * 
 * 主要特性：
 * - 自动创建 Bucket（如果不存在）
 * - 按日期（yyyy/MM/dd）组织对象存储路径
 * - 支持生成有时效性的预签名访问 URL
 * - 流式下载，避免大文件内存溢出
 */
@Service
public class MinioStorageService {

    @Autowired
    private MinioClient minioClient;

    @Autowired
    private MinioConfig minioConfig;

    /**
     * 上传文件到 MinIO 存储
     * 
     * @param file 上传的文件对象，MultipartFile 类型
     * @param businessType 业务类型（可选），如：avatar、document
     * @param businessId 业务ID（可选），关联具体业务表的ID
     * @return 文件在 MinIO 中的对象名称（相对路径），如：2024/04/02/abc123.jpg
     * @throws Exception 如果上传失败（Bucket 不存在、权限问题等）
     * 
     * 功能说明：
     * - 检查 Bucket 是否存在，不存在则自动创建
     * - 使用 UUID 生成唯一对象名避免冲突
     * - 按日期（yyyy/MM/dd）组织对象存储路径
     * - 直接从 MultipartFile 输入流上传，避免临时文件
     * - 设置正确的 Content-Type
     */
    public String uploadFile(MultipartFile file, String businessType, Long businessId) throws Exception {
        String bucketName = minioConfig.getBucketName();
        
        boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!found) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }

        String originalFileName = file.getOriginalFilename();
        String newFileName = FileUtil.generateFileName(originalFileName);
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String objectName = datePath + "/" + newFileName;

        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(objectName)
                    .stream(inputStream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build()
            );
        }

        return objectName;
    }

    /**
     * 从 MinIO 删除文件
     * 
     * @param filePath 文件在 MinIO 中的对象名称（相对路径），如：2024/04/02/abc123.jpg
     * @throws Exception 如果删除失败（对象不存在、权限问题等）
     * 
     * 功能说明：
     * - 直接从 MinIO 删除指定对象
     * - 即使对象不存在也会成功返回（MinIO API 特性）
     */
    public void deleteFile(String filePath) throws Exception {
        String bucketName = minioConfig.getBucketName();
        minioClient.removeObject(
            RemoveObjectArgs.builder()
                .bucket(bucketName)
                .object(filePath)
                .build()
        );
    }

    /**
     * 从 MinIO 获取文件输入流
     * 
     * @param filePath 文件在 MinIO 中的对象名称（相对路径），如：2024/04/02/abc123.jpg
     * @return InputStream 对象，用于读取文件内容
     * @throws Exception 如果获取失败（对象不存在、权限问题等）
     * 
     * 功能说明：
     * - 返回 MinIO 对象的输入流
     * - 支持大文件流式读取，避免内存溢出
     * - 调用方需要负责关闭输入流
     */
    public InputStream getFile(String filePath) throws Exception {
        String bucketName = minioConfig.getBucketName();
        return minioClient.getObject(
            GetObjectArgs.builder()
                .bucket(bucketName)
                .object(filePath)
                .build()
        );
    }

    /**
     * 生成预签名的访问 URL
     * 
     * @param filePath 文件在 MinIO 中的对象名称（相对路径），如：2024/04/02/abc123.jpg
     * @param expires URL 有效期，单位：秒
     * @return 预签名的访问 URL，可直接在浏览器中访问
     * @throws Exception 如果生成失败（对象不存在、权限问题等）
     * 
     * 功能说明：
     * - 生成有时效性的 GET 请求 URL
     * - 前端可以直接使用该 URL 预览或下载文件
     * - 不需要暴露 MinIO 的 AccessKey 和 SecretKey
     * - 适用于图片、文档等文件的在线预览
     * 
     * 示例：
     * - expires = 3600 → URL 有效期 1 小时
     */
    public String getPresignedUrl(String filePath, int expires) throws Exception {
        String bucketName = minioConfig.getBucketName();
        return minioClient.getPresignedObjectUrl(
            GetPresignedObjectUrlArgs.builder()
                .bucket(bucketName)
                .object(filePath)
                .method(Method.GET)
                .expiry(expires, TimeUnit.SECONDS)
                .build()
        );
    }
}
