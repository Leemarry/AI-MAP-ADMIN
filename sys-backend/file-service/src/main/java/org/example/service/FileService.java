package org.example.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.example.entity.File;

import java.util.List;

/**
 * 文件服务接口
 * 继承 MyBatis-Plus 的 IService，提供基础 CRUD 功能
 * 
 * 主要功能：
 * - 继承 IService 获得 save、update、remove、list 等基础方法
 * - 扩展 MD5 查询方法用于文件去重
 */
public interface FileService extends IService<File> {
    
    /**
     * 根据 MD5 值查询文件
     * 
     * @param md5 文件的 MD5 值（32位十六进制字符串）
     * @return File 对象，如果找到匹配的文件；如果没有找到返回 null
     * 
     * 功能说明：
     * - 用于文件去重：上传前先查询是否已存在相同 MD5 的文件
     * - 如果已存在，直接返回已有文件信息，避免重复上传
     * - 只查询未软删除的文件（MyBatis-Plus 自动过滤）
     * 
     * 使用场景：
     * - 用户上传头像时，如果之前上传过相同图片，直接复用
     * - 节省存储空间和上传时间
     */
    File getByMd5(String md5);
    
    /**
     * 批量根据文件 ID 列表查询文件
     * 
     * @param fileIds 文件 ID 列表
     * @return 文件列表
     */
    List<File> getFilesByIds(List<Long> fileIds);
    
    /**
     * 批量删除文件
     * 
     * @param fileIds 文件 ID 列表
     */
    void deleteFilesByIds(List<Long> fileIds);
}
