package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.example.entity.File;
import org.example.mapper.FileMapper;
import org.example.service.FileService;
import org.example.service.MinioStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * 文件服务实现类
 * 实现 FileService 接口，提供具体的业务逻辑
 * 
 * 继承关系：
 * - ServiceImpl<FileMapper, File>：获得 MyBatis-Plus 的基础 CRUD 实现
 * - FileService：自定义的业务接口
 */
@Service
public class FileServiceImpl extends ServiceImpl<FileMapper, File> implements FileService {

    @Autowired
    private MinioStorageService minioStorageService;

    /**
     * 根据 MD5 值查询文件
     * 
     * @param md5 文件的 MD5 值（32位十六进制字符串）
     * @return File 对象，如果找到匹配的文件；如果没有找到或 md5 为空返回 null
     * 
     * 实现说明：
     * - 使用 MyBatis-Plus 的 LambdaQueryWrapper 构建查询条件
     * - 查询条件：md5 = 参数值
     * - 使用 getOne() 方法获取单个结果
     * - 自动过滤已软删除的文件（由 MyBatis-Plus 的 @TableLogic 注解处理）
     * 
     * 注意事项：
     * - 如果 md5 参数为 null 或空字符串，直接返回 null，不执行查询
     * - 如果有多条记录匹配相同 MD5，只返回第一条
     */
    @Override
    public File getByMd5(String md5) {
        if (md5 == null || md5.isEmpty()) {
            return null;
        }
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(File::getMd5, md5);
        return getOne(wrapper);
    }

    @Override
    public List<File> getFilesByIds(List<Long> fileIds) {
        if (CollectionUtils.isEmpty(fileIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<File> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(File::getId, fileIds);
        return list(wrapper);
    }

    @Override
    public void deleteFilesByIds(List<Long> fileIds) {
        if (CollectionUtils.isEmpty(fileIds)) {
            return;
        }
        List<File> files = getFilesByIds(fileIds);
        for (File file : files) {
            try {
                minioStorageService.deleteFile(file.getFilePath());
            } catch (Exception e) {
                throw new RuntimeException("删除文件失败: " + e.getMessage(), e);
            }
        }
        removeByIds(fileIds);
    }
}
