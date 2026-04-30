package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.dto.CompanyCreateRequest;
import org.example.dto.CompanyPageRequest;
import org.example.dto.CompanyUpdateRequest;
import org.example.entity.Company;
import org.example.vo.CompanyVO;

import java.util.List;

/**
 * 公司服务接口
 */
public interface CompanyService {
    /** 分页查询公司 */
    Page<CompanyVO> pageCompanies(CompanyPageRequest request);
    /** 根据ID查询公司 */
    CompanyVO getCompanyById(Long companyId);
    /** 创建公司 */
    Company createCompany(CompanyCreateRequest request);
    /** 更新公司 */
    void updateCompany(Long companyId, CompanyUpdateRequest request);
    /** 删除公司（软删除） */
    void deleteCompany(Long companyId);
    /** 查询所有公司列表（下拉选择用） */
    List<CompanyVO> listAllCompanies();
}
