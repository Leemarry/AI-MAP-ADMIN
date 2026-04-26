package org.example.feign;

import org.example.common.Result;
import org.example.entity.File;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文件服务 Feign 客户端
 * 
 * 功能说明：
 * - 用于 auth-service 远程调用 file-service 的接口
 * - 提供文件预览、批量查询、批量删除等功能
 * 
 * 配置说明：
 * - name: 服务名称，用于服务发现
 * - url: 文件服务地址，可通过配置文件 file-service.url 覆盖
 * - 默认地址: http://localhost:8802
 */
@FeignClient(name = "file-service")
public interface FileServiceClient {

    /**
     * 上传文件信息
     *
     */
    @PostMapping("/file/minio/tempupload")
    Result<File> tempupload();


    /**
     * 获取文件预览 URL
     * 
     * 功能说明：
     * - 生成有时效性的预签名访问 URL
     * - 前端可以直接使用该 URL 在浏览器中预览图片
     * - URL 有效期默认为 1 小时
     * 
     * @param id 文件 ID
     * @return Result<String> 包含预览 URL 的响应结果
     */
    @GetMapping("/file/minio/preview/{id}")
    Result<String> getPreviewUrl(@PathVariable("id") Long id);

    /**
     * 批量查询文件信息
     * 
     * 功能说明：
     * - 根据文件 ID 列表一次性查询多个文件信息
     * - 用于用户列表分页时批量获取头像信息
     * - 避免 N+1 查询问题，提升性能
     * 
     * @param fileIds 文件 ID 列表
     * @return Result<List<File>> 包含文件信息列表的响应结果
     */
    @PostMapping("/file/minio/batch")
    Result<List<File>> getFilesByIds(@RequestBody List<Long> fileIds);

    /**
     * 批量删除文件
     * 
     * 功能说明：
     * - 同时删除 MinIO 中的物理文件和数据库记录
     * - 删除用户时级联删除用户头像
     * - 支持 Seata 分布式事务，失败时自动回滚
     * 
     * @param fileIds 文件 ID 列表
     * @return Result<Void> 操作结果
     */
    @DeleteMapping("/file/minio/batch")
    Result<Void> deleteFilesByIds(@RequestBody List<Long> fileIds);

    @PostMapping("/file/minio/preview/batch")
    Result<Map<Long, String>> getPreviewUrls(@RequestBody List<Long> fileIds);
}
