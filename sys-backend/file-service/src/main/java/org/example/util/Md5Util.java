package org.example.util;

import cn.hutool.crypto.digest.DigestUtil;

import java.io.File;
import java.io.InputStream;

/**
 * MD5 工具类
 * 提供文件和字符串的 MD5 计算功能
 * 
 * 主要用途：
 * - 计算文件 MD5 值用于去重
 * - 校验文件完整性
 * - 计算字符串 MD5 值
 */
public class Md5Util {

    /**
     * 计算文件的 MD5 值
     * 
     * @param file 要计算的文件对象
     * @return 文件的 MD5 哈希值（32位十六进制字符串）
     * 
     * 功能说明：
     * - 使用 Hutool 的 DigestUtil 工具类
     * - 适用于文件去重判断
     * - 相同文件内容会生成相同的 MD5 值
     */
    public static String getFileMd5(File file) {
        return DigestUtil.md5Hex(file);
    }

    /**
     * 计算输入流的 MD5 值
     * 
     * @param inputStream 要计算的输入流
     * @return 输入流内容的 MD5 哈希值（32位十六进制字符串）
     * 
     * 功能说明：
     * - 适用于上传时直接从 MultipartFile 获取输入流计算
     * - 不需要保存临时文件即可计算 MD5
     * - 注意：调用方需要负责关闭输入流
     */
    public static String getFileMd5(InputStream inputStream) {
        return DigestUtil.md5Hex(inputStream);
    }

    /**
     * 计算字符串的 MD5 值
     * 
     * @param content 要计算的字符串内容
     * @return 字符串的 MD5 哈希值（32位十六进制字符串）
     * 
     * 功能说明：
     * - 适用于字符串内容的哈希计算
     * - 可用于密码加密（注意：实际项目中建议使用更安全的算法如 BCrypt）
     */
    public static String getStringMd5(String content) {
        return DigestUtil.md5Hex(content);
    }
}
