package org.example.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类
 * 
 * 功能说明：
 * - 配置 MyBatis-Plus 的分页插件
 * - 支持 MySQL 数据库的分页查询
 * 
 * 使用说明：
 * - 在 Service 层使用 Page<T> 对象进行分页查询
 * - 示例：Page<User> page = new Page<>(1, 10);
 * - userMapper.selectPage(page, wrapper);
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * MyBatis-Plus 拦截器配置
     * 
     * 功能说明：
     * - 添加分页拦截器，支持自动分页
     * - 指定数据库类型为 MySQL
     * 
     * @return MybatisPlusInterceptor 拦截器实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加 MySQL 分页拦截器
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
