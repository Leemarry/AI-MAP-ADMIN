package org.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.common.Result;
import org.example.entity.File;
import org.example.enums.FileStatusEnum;
import org.example.enums.StorageTypeEnum;
import org.example.service.FileService;
import org.example.service.LocalStorageService;
import org.example.util.FileUtil;
import org.example.util.Md5Util;
import org.example.vo.UserContext;
import org.example.vo.VerifyResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 本地文件存储控制器
 * 提供文件的上传、删除、查询等接口
 * <p>
 * 接口路径统一前缀：/api/file（在 application.yml 中配置的 context-path）
 */
@RestController
@RequestMapping("/local")
public class LocalFileController {

    @Autowired
    private FileService fileService;

    @Autowired
    private LocalStorageService localStorageService;

    /**
     * 上传文件到本地存储
     * <p>
     * 请求方式：POST
     * 请求路径：/api/file/upload
     *
     * @param file         上传的文件对象，MultipartFile 类型
     * @param businessType 业务类型（可选），如：avatar、document、image 等
     * @param businessId   业务ID（可选），关联具体业务表的ID
     * @param uploadUserId 上传用户ID（可选），关联 users 表
     * @return 操作结果，成功时返回上传后的文件信息
     * <p>
     * 功能说明：
     * - 自动计算文件 MD5 值用于去重
     * - 如果文件已存在（相同 MD5），直接返回已有文件信息
     * - 图片文件自动生成 200x200 缩略图
     * - 按日期（yyyy/MM/dd）组织文件存储目录
     */
    @PostMapping("/upload")
    public Result<File> upload(@RequestParam("file") MultipartFile file,
                               @RequestParam(value = "businessType", required = false) String businessType,
                               @RequestParam(value = "businessId", required = false) Long businessId) {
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
            Long userId = user.getUserId();
            // 获取用户名
            String username = user.getUsername();

            System.out.println("当前登录用户ID：" + userId);
            System.out.println("当前登录用户名：" + username);

            String filePath = localStorageService.uploadFile(file, businessType, businessId);

            File fileEntity = new File();
            fileEntity.setFileName(file.getOriginalFilename());
            fileEntity.setFilePath(filePath);
            fileEntity.setFileSize(file.getSize());
            fileEntity.setFileType(FileUtil.getContentType(file));
            fileEntity.setFileExt(FileUtil.getFileExtension(file.getOriginalFilename()));
            fileEntity.setMd5(md5);
            fileEntity.setStorageType(StorageTypeEnum.LOCAL.getCode());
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
     * 删除文件（软删除 + 物理删除）
     * <p>
     * 请求方式：DELETE
     * 请求路径：/api/file/{id}
     *
     * @param id 文件ID，从 URL 路径中获取
     * @return 操作结果，无数据返回
     * <p>
     * 功能说明：
     * - 先删除本地存储的文件（包括缩略图，如果是图片）
     * - 然后软删除数据库记录（设置 deleted_at 字段）
     * - 如果文件不存在，返回错误提示
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable("id") Long id) {
        File file = fileService.getById(id);
        if (file == null) {
            return Result.error("文件不存在");
        }

        // 条件：id = ? AND storage_type = 1
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(File::getId, id)
                .eq(File::getStorageType, StorageTypeEnum.LOCAL.getCode()); // 必须是本地存储

        // 同时按 ID + 存储类型删除
        boolean removed = fileService.remove(wrapper);
        if (!removed) {
            return Result.error("文件不存在或非本地存储，无法删除");
        }
        localStorageService.deleteFile(file.getFilePath());

        return Result.success();
    }

    /**
     * 根据 ID 查询文件信息
     * <p>
     * 请求方式：GET
     * 请求路径：/api/file/{id}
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
     * 根据业务类型和业务ID查询文件列表
     * <p>
     * 请求方式：GET
     * 请求路径：/api/file/business/{type}/{id}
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
}
