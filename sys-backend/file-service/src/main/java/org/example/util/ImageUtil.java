package org.example.util;

import net.coobird.thumbnailator.Thumbnails;

import java.io.File;
import java.io.IOException;

/**
 * 图片处理工具类
 * 提供图片缩略图生成功能
 * 
 * 主要用途：
 * - 为上传的图片自动生成缩略图
 * - 支持自定义缩略图尺寸
 * - 使用 Thumbnailator 库实现，简单高效
 */
public class ImageUtil {

    /**
     * 生成图片缩略图
     * 
     * @param sourceFile 源图片文件对象
     * @param targetFile 目标缩略图文件对象
     * @param width 缩略图宽度（像素）
     * @param height 缩略图高度（像素）
     * @throws IOException 如果文件读取或写入失败
     * 
     * 功能说明：
     * - 使用 Thumbnailator 库进行图片缩放
     * - 保持图片原始宽高比，不会变形
     * - 输出质量设置为 0.8（80%），平衡质量和文件大小
     * - 支持的图片格式：JPG、PNG、GIF、BMP 等
     * 
     * 示例：
     * - 原图 1920x1080，目标 200x200 → 生成 200x112 的缩略图（保持 16:9 比例）
     */
    public static void generateThumbnail(File sourceFile, File targetFile, int width, int height) throws IOException {
        Thumbnails.of(sourceFile)
                .size(width, height)
                .outputQuality(0.8)
                .toFile(targetFile);
    }

    /**
     * 生成图片缩略图（使用文件路径）
     * 
     * @param sourcePath 源图片文件路径
     * @param targetPath 目标缩略图文件路径
     * @param width 缩略图宽度（像素）
     * @param height 缩略图高度（像素）
     * @throws IOException 如果文件读取或写入失败
     * 
     * 功能说明：
     * - 与 generateThumbnail(File, File, int, int) 功能相同
     * - 只是参数从文件对象改为文件路径字符串
     * - 内部会自动创建 File 对象
     */
    public static void generateThumbnail(String sourcePath, String targetPath, int width, int height) throws IOException {
        generateThumbnail(new File(sourcePath), new File(targetPath), width, height);
    }

    /**
     * 获取缩略图文件路径
     * 
     * @param filePath 原始文件路径
     * @return 缩略图文件路径，格式：原路径_thumb.扩展名
     * 
     * 功能说明：
     * - 在原始文件名和扩展名之间插入 "_thumb" 后缀
     * - 保持原始文件的目录结构和扩展名
     * - 用于生成缩略图文件的存储路径
     * 
     * 示例：
     * - "/uploads/2024/04/02/abc123.jpg" → "/uploads/2024/04/02/abc123_thumb.jpg"
     * - "/uploads/image" → "/uploads/image_thumb"（无扩展名）
     */
    public static String getThumbnailPath(String filePath) {
        int lastDotIndex = filePath.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return filePath + "_thumb";
        }
        return filePath.substring(0, lastDotIndex) + "_thumb" + filePath.substring(lastDotIndex);
    }
}
