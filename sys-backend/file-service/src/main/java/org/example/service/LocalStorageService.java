package org.example.service;

import org.example.config.StorageProperties;
import org.example.util.FileUtil;
import org.example.util.ImageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 本地文件存储服务
 * 提供文件的本地存储、删除、获取等功能
 * 
 * 主要特性：
 * - 按日期（yyyy/MM/dd）组织文件存储目录
 * - 图片文件自动生成缩略图
 * - 支持缩略图的同步删除
 */
@Service
public class LocalStorageService {

    @Autowired
    private StorageProperties storageProperties;

    /**
     * 上传文件到本地存储
     * 
     * @param file 上传的文件对象，MultipartFile 类型
     * @param businessType 业务类型（可选），如：avatar、document
     * @param businessId 业务ID（可选），关联具体业务表的ID
     * @return 文件的相对存储路径，如：2024/04/02/abc123.jpg
     * @throws IOException 如果文件写入失败
     * 
     * 功能说明：
     * - 自动创建日期目录（yyyy/MM/dd）
     * - 使用 UUID 生成唯一文件名避免冲突
     * - 如果是图片文件，自动生成 200x200 缩略图
     * - 缩略图文件名格式：原文件名_thumb.扩展名
     * 
     * 存储路径示例：
     * - 完整路径：E:/Amireux/Music/uploadData/2024/04/02/abc123.jpg
     * - 返回路径：2024/04/02/abc123.jpg
     */
    public String uploadFile(MultipartFile file, String businessType, Long businessId) throws IOException {
        String originalFileName = file.getOriginalFilename();
        String newFileName = FileUtil.generateFileName(originalFileName);
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = datePath + "/" + newFileName;
        String fullPath = storageProperties.getPath() + File.separator + relativePath;
        
        Path path = Paths.get(fullPath);
        Files.createDirectories(path.getParent());
        file.transferTo(path.toFile());
        
        String fileExt = FileUtil.getFileExtension(originalFileName);
        if (FileUtil.isImage(fileExt)) {
            String thumbPath = ImageUtil.getThumbnailPath(fullPath);
            ImageUtil.generateThumbnail(fullPath, thumbPath, 200, 200);
        }
        
        return relativePath;
    }

    /**
     * 删除本地存储的文件
     * 
     * @param filePath 文件的相对路径，如：2024/04/02/abc123.jpg
     * 
     * 功能说明：
     * - 根据相对路径构建完整路径
     * - 删除原始文件
     * - 如果是图片文件，同时删除对应的缩略图
     * - 即使文件不存在也不会报错，安全删除
     */
    public void deleteFile(String filePath) {
        String fullPath = storageProperties.getPath() + File.separator + filePath;
        File file = new File(fullPath);
        if (file.exists()) {
            file.delete();
        }
        
        String fileExt = FileUtil.getFileExtension(filePath);
        if (FileUtil.isImage(fileExt)) {
            String thumbPath = ImageUtil.getThumbnailPath(fullPath);
            File thumbFile = new File(thumbPath);
            if (thumbFile.exists()) {
                thumbFile.delete();
            }
        }
    }

    /**
     * 获取本地存储的文件对象
     * 
     * @param filePath 文件的相对路径，如：2024/04/02/abc123.jpg
     * @return File 对象，表示本地文件
     * 
     * 功能说明：
     * - 根据相对路径构建完整路径
     * - 返回 File 对象，调用方可以读取文件内容
     * - 注意：文件可能不存在，调用方需要判断
     */
    public File getFile(String filePath) {
        String fullPath = storageProperties.getPath() + File.separator + filePath;
        return new File(fullPath);
    }
}
