package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.entity.Company;

/**
 * 公司Mapper接口
 */
@Mapper
public interface CompanyMapper extends BaseMapper<Company> {
}
