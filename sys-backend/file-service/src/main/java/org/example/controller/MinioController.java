package org.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.common.Result;
import org.example.entity.File;
import org.example.enums.FileStatusEnum;
import org.example.enums.StorageTypeEnum;
import org.example.service.FileService;
import org.example.service.MinioStorageService;
import org.example.util.FileUtil;
import org.example.util.Md5Util;
import org.example.vo.UserContext;
import org.example.vo.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * MinIO 文件存储控制器
 * 提供文件的上传、删除、下载、预览、查询等接口
 * <p>
 * 接口路径统一前缀：/api/minio（在 application.yml 中配置的 context-path）
 */
@RestController
@RequestMapping("/minio")
public class MinioController {

    @Autowired
    private FileService fileService;

    @Autowired
    private MinioStorageService minioStorageService;




    @PostMapping("/tempupload")
    public Result<File> tempupload(@RequestParam("file") MultipartFile file,
                               @RequestParam(value = "businessType", required = false) String businessType,
                               @RequestParam(value = "businessId", required = false) Long businessId,
                                   @RequestParam(value = "tempUserId", required = false) String tempUserId,
                                   @RequestParam(value = "tempUserName", required = false) String tempUserName,
                               HttpServletRequest request) {
        try {
            String md5 = Md5Util.getFileMd5(file.getInputStream());
            File existFile = fileService.getByMd5(md5);
            if (existFile != null) {
                return Result.success(existFile);
            }


            // ==========================================
            // 这里直接获取当前登录用户！！！
            // ==========================================
            VerifyResponse user = UserContext.get();

            // 获取用户ID
            Long userId = user.getUserId(); // 上传用户ID，关联 users 表
            // 获取用户名
            String username = user.getUsername();

            System.out.println("当前登录用户ID：" + userId);

            String filePath = minioStorageService.uploadFile(file, businessType, businessId);

            File fileEntity = new File();
            fileEntity.setFileName(file.getOriginalFilename());
            fileEntity.setFilePath(filePath);
            fileEntity.setFileSize(file.getSize());
            fileEntity.setFileType(FileUtil.getContentType(file));
            fileEntity.setFileExt(FileUtil.getFileExtension(file.getOriginalFilename()));
            fileEntity.setMd5(md5);
            fileEntity.setStorageType(StorageTypeEnum.MINIO.getCode());
            fileEntity.setUploadUserId(userId);
            fileEntity.setBusinessType(businessType);
            fileEntity.setBusinessId(businessId);
            fileEntity.setStatus(FileStatusEnum.NORMAL.getCode());

            fileService.save(fileEntity);
            return Result.success(fileEntity);
        } catch (Exception e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传文件到 MinIO 存储
     * <p>
     * 请求方式：POST
     * 请求路径：/api/minio/upload
     *
     * @param file         上传的文件对象，MultipartFile 类型
     * @param businessType 业务类型（可选），如：avatar、document、image 等
     * @param businessId   业务ID（可选），关联具体业务表的ID
     * @return 操作结果，成功时返回上传后的文件信息
     * <p>
     * 功能说明：
     * - 自动计算文件 MD5 值用于去重
     * - 如果文件已存在（相同 MD5），直接返回已有文件信息
     * - 自动创建 Bucket（如果不存在）
     * - 按日期（yyyy/MM/dd）组织对象存储路径
     */
    @PostMapping("/upload")
    public Result<File> upload(@RequestParam("file") MultipartFile file,
                               @RequestParam(value = "businessType", required = false) String businessType,
                               @RequestParam(value = "businessId", required = false) Long businessId,
                               HttpServletRequest request) {
        try {
            String md5 = Md5Util.getFileMd5(file.getInputStream());
            File existFile = fileService.getByMd5(md5);
            if (existFile != null) {
                return Result.success(existFile);
            }


            // ==========================================
            // 这里直接获取当前登录用户！！！
            // ========================================== 
            VerifyResponse user = UserContext.get();

            // 获取用户ID
            Long userId = user.getUserId(); // 上传用户ID，关联 users 表
            // 获取用户名
            String username = user.getUsername();

            System.out.println("当前登录用户ID：" + userId);

            String filePath = minioStorageService.uploadFile(file, businessType, businessId);

            File fileEntity = new File();
            fileEntity.setFileName(file.getOriginalFilename());
            fileEntity.setFilePath(filePath);
            fileEntity.setFileSize(file.getSize());
            fileEntity.setFileType(FileUtil.getContentType(file));
            fileEntity.setFileExt(FileUtil.getFileExtension(file.getOriginalFilename()));
            fileEntity.setMd5(md5);
            fileEntity.setStorageType(StorageTypeEnum.MINIO.getCode());
            fileEntity.setUploadUserId(userId);
            fileEntity.setBusinessType(businessType);
            fileEntity.setBusinessId(businessId);
            fileEntity.setStatus(FileStatusEnum.NORMAL.getCode());

            fileService.save(fileEntity);
            return Result.success(fileEntity);
        } catch (Exception e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }

    /**
     * 删除 MinIO 中的文件（软删除 + 物理删除）
     * <p>
     * 请求方式：DELETE
     * 请求路径：/api/minio/{id}
     *
     * @param id 文件ID，从 URL 路径中获取
     * @return 操作结果，无数据返回
     * <p>
     * 功能说明：
     * - 先删除 MinIO 中的对象
     * - 然后软删除数据库记录（设置 deleted_at 字段）
     * - 如果文件不存在，返回错误提示
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        try {
            File file = fileService.getById(id);
            if (file == null) {
                return Result.error("文件不存在");
            }

            minioStorageService.deleteFile(file.getFilePath());
            fileService.removeById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("文件删除失败: " + e.getMessage());
        }
    }

    /**
     * 根据 ID 查询文件信息
     * <p>
     * 请求方式：GET
     * 请求路径：/api/minio/{id}
     *
     * @param id 文件ID，从 URL 路径中获取
     * @return 操作结果，包含查询到的文件信息
     * <p>
     * 功能说明：
     * - 自动过滤已软删除的文件（MyBatis-Plus 自动处理）
     * - 返回文件的完整元数据信息
     */
    @GetMapping("/{id}")
    public Result<File> getById(@PathVariable("id") Long id) {
        File file = fileService.getById(id);
        return Result.success(file);
    }

    /**
     * 下载文件（从 MinIO 流式下载）
     * <p>
     * 请求方式：GET
     * 请求路径：/api/minio/download/{id}
     *
     * @param id       文件ID，从 URL 路径中获取
     * @param response HTTP 响应对象，用于输出文件流
     *                 <p>
     *                 功能说明：
     *                 - 从 MinIO 获取文件输入流
     *                 - 直接流式输出到 HTTP 响应，避免内存溢出
     *                 - 设置正确的 Content-Type 和 Content-Disposition 头
     *                 - 文件名支持中文（ISO-8859-1 编码）
     */
    @GetMapping("/download/{id}")
    public void download(@PathVariable("id") Long id, HttpServletResponse response) {
        try {
            File file = fileService.getById(id);
            if (file == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                return;
            }

            try (InputStream inputStream = minioStorageService.getFile(file.getFilePath());
                 OutputStream outputStream = response.getOutputStream()) {

                response.setContentType(file.getFileType());
                response.setHeader("Content-Disposition", "attachment; filename=\"" +
                        new String(file.getFileName().getBytes("UTF-8"), "ISO-8859-1") + "\"");

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 获取文件预览链接（预签名 URL）
     * <p>
     * 请求方式：GET
     * 请求路径：/api/minio/preview/{id}
     *
     * @param id 文件ID，从 URL 路径中获取
     * @return 操作结果，包含预签名的访问 URL
     * <p>
     * 功能说明：
     * - 生成有时效性的访问 URL（默认 3600 秒，即 1 小时）
     * - 前端可以直接使用该 URL 在浏览器中预览或下载
     * - 适用于图片、文档等文件的在线预览
     */
    @GetMapping("/preview/{id}")
    public Result<String> getPreviewUrl(@PathVariable("id") Long id) {
        try {
            File file = fileService.getById(id);
            if (file == null) {
                return Result.error("文件不存在");
            }

            String url = minioStorageService.getPresignedUrl(file.getFilePath(), 3600);
            return Result.success(url);
        } catch (Exception e) {
            return Result.error("获取预览链接失败: " + e.getMessage());
        }
    }

    @PostMapping("/preview/batch")
    public Result<Map<Long, String>> getPreviewUrls(@RequestBody List<Long> fileIds) {
        try {
            if (fileIds == null || fileIds.isEmpty()) {
                return Result.success(Collections.emptyMap());
            }

            List<File> files = fileService.getFilesByIds(fileIds);
            Map<Long, String> urlMap = new java.util.HashMap<>();

            for (File file : files) {
                if (file != null) {
                    String url = minioStorageService.getPresignedUrl(file.getFilePath(), 3600);
                    urlMap.put(file.getId(), url);
                }
            }

            return Result.success(urlMap);
        } catch (Exception e) {
            return Result.error("批量获取预览链接失败: " + e.getMessage());
        }
    }

    /**
     * 根据业务类型和业务ID查询文件列表
     * <p>
     * 请求方式：GET
     * 请求路径：/api/minio/business/{type}/{id}
     *
     * @param businessType 业务类型，从 URL 路径中获取，如：avatar、document
     * @param businessId   业务ID，从 URL 路径中获取
     * @return 操作结果，包含符合条件的文件列表
     * <p>
     * 功能说明：
     * - 查询指定业务关联的所有文件
     * - 按创建时间倒序排列，最新的在前
     * - 自动过滤已软删除的文件
     */
    @GetMapping("/business/{type}/{id}")
    public Result<java.util.List<File>> getByBusiness(@PathVariable("type") String businessType,
                                                      @PathVariable("id") Long businessId) {
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(File::getBusinessType, businessType);
        wrapper.eq(File::getBusinessId, businessId);
        wrapper.orderByDesc(File::getCreatedAt);
        java.util.List<File> files = fileService.list(wrapper);
        return Result.success(files);
    }

    @PostMapping("/batch")
    public Result<java.util.List<File>> getFilesByIds(@RequestBody java.util.List<Long> fileIds) {
        java.util.List<File> files = fileService.getFilesByIds(fileIds);
        return Result.success(files);
    }

    @DeleteMapping("/batch")
    public Result<Void> deleteFilesByIds(@RequestBody java.util.List<Long> fileIds) {
        try {
            fileService.deleteFilesByIds(fileIds);
            return Result.success();
        } catch (Exception e) {
            return Result.error("批量删除文件失败: " + e.getMessage());
        }
    }
}
