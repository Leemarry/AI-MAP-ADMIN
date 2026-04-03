package org.example.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

/**
 * 文件工具类
 * 提供文件名、扩展名、MIME类型等处理功能
 * 
 * 主要用途：
 * - 提取和处理文件扩展名
 * - 生成唯一文件名
 * - 获取文件 MIME 类型
 * - 判断文件是否为图片
 */
public class FileUtil {

    /**
     * 获取文件扩展名
     * 
     * @param fileName 原始文件名，如：photo.jpg、document.pdf
     * @return 文件扩展名（小写），如：jpg、pdf；如果无扩展名返回空字符串
     * 
     * 功能说明：
     * - 自动转换为小写
     * - 处理文件名中包含多个点的情况，取最后一个点之后的内容
     * - 如果文件名没有点，返回空字符串
     * 
     * 示例：
     * - "photo.JPG" → "jpg"
     * - "document" → ""
     * - "archive.tar.gz" → "gz"
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1).toLowerCase();
    }

    /**
     * 生成唯一文件名
     * 
     * @param originalFileName 原始文件名，用于提取扩展名
     * @return 唯一文件名，格式：UUID.扩展名（如果有扩展名）
     * 
     * 功能说明：
     * - 使用 UUID 生成唯一文件名，避免文件名冲突
     * - 保留原始文件的扩展名
     * - 如果原始文件没有扩展名，则只返回 UUID
     * 
     * 示例：
     * - "photo.jpg" → "550e8400e29b41d4a716446655440000.jpg"
     * - "readme" → "550e8400e29b41d4a716446655440000"
     */
    public static String generateFileName(String originalFileName) {
        String extension = getFileExtension(originalFileName);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        if (extension.isEmpty()) {
            return uuid;
        }
        return uuid + "." + extension;
    }

    /**
     * 获取文件的 MIME 类型
     * 
     * @param file Spring 的 MultipartFile 对象
     * @return 文件的 MIME 类型，如：image/jpeg、application/pdf
     * 
     * 功能说明：
     * - 从 MultipartFile 的 Content-Type 头中获取
     * - 如果无法获取，返回默认的 "application/octet-stream"
     * - 用于设置 HTTP 响应的 Content-Type
     */
    public static String getContentType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || contentType.isEmpty()) {
            return "application/octet-stream";
        }
        return contentType;
    }

    /**
     * 判断文件是否为图片
     * 
     * @param fileExtension 文件扩展名（不区分大小写）
     * @return true 如果是图片，false 否则
     * 
     * 功能说明：
     * - 支持的图片格式：jpg、jpeg、png、gif、bmp、webp
     * - 扩展名不区分大小写
     * - 用于判断是否需要生成缩略图
     * 
     * 示例：
     * - "jpg" → true
     * - "JPG" → true
     * - "pdf" → false
     */
    public static boolean isImage(String fileExtension) {
        if (fileExtension == null) {
            return false;
        }
        String ext = fileExtension.toLowerCase();
        return ext.equals("jpg") || ext.equals("jpeg") || ext.equals("png") || 
               ext.equals("gif") || ext.equals("bmp") || ext.equals("webp");
    }
}
