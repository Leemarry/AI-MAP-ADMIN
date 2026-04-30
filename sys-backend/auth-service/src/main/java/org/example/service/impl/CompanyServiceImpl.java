package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.common.Result;
import org.example.dto.CompanyCreateRequest;
import org.example.dto.CompanyPageRequest;
import org.example.dto.CompanyUpdateRequest;
import org.example.entity.Company;
import org.example.feign.FileServiceClient;
import org.example.mapper.CompanyMapper;
import org.example.service.CompanyService;
import org.example.utils.LogUtils;
import org.example.vo.CompanyVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 公司服务实现
 */
@Service
public class CompanyServiceImpl implements CompanyService {

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private FileServiceClient fileServiceClient;

    @Override
    public Page<CompanyVO> pageCompanies(CompanyPageRequest request) {
        Page<Company> page = new Page<>(request.getPage(), request.getSize());
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getCompanyName())) {
            wrapper.like(Company::getCompanyName, request.getCompanyName());
        }
        wrapper.orderByDesc(Company::getCreatedAt);
        Page<Company> companyPage = companyMapper.selectPage(page, wrapper);
        Page<CompanyVO> resultPage = new Page<>(companyPage.getCurrent(), companyPage.getSize(), companyPage.getTotal());
        List<CompanyVO> vos = companyPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        fillLogoUrls(vos);
        resultPage.setRecords(vos);
        return resultPage;
    }

    @Override
    public CompanyVO getCompanyById(Long companyId) {
        Company company = companyMapper.selectById(companyId);
        if (company == null) {
            return null;
        }
        CompanyVO vo = convertToVO(company);
        fillLogoUrl(vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Company createCompany(CompanyCreateRequest request) {
        Company company = new Company();
        BeanUtils.copyProperties(request, company);
        companyMapper.insert(company);
        return company;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompany(Long companyId, CompanyUpdateRequest request) {
        Company company = companyMapper.selectById(companyId);
        if (company == null) {
            throw new RuntimeException("公司不存在");
        }
        if (request.getCompanyName() != null) {
            company.setCompanyName(request.getCompanyName());
        }
        if (request.getCompanyAddress() != null) {
            company.setCompanyAddress(request.getCompanyAddress());
        }
        if (request.getCompanyContact() != null) {
            company.setCompanyContact(request.getCompanyContact());
        }
        if (request.getCompanyPhone() != null) {
            company.setCompanyPhone(request.getCompanyPhone());
        }
        if (request.getCompanyEmail() != null) {
            company.setCompanyEmail(request.getCompanyEmail());
        }
        if (request.getCompanyIntro() != null) {
            company.setCompanyIntro(request.getCompanyIntro());
        }
        if (request.getLogoId() != null) {
            company.setLogoId(request.getLogoId());
        }
        companyMapper.updateById(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCompany(Long companyId) {
        Company company = companyMapper.selectById(companyId);
        if (company == null) {
            throw new RuntimeException("公司不存在");
        }
        companyMapper.deleteById(companyId);
    }

    @Override
    public List<CompanyVO> listAllCompanies() {
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Company::getCompanyName);
        List<Company> companies = companyMapper.selectList(wrapper);
        return companies.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    private CompanyVO convertToVO(Company company) {
        CompanyVO vo = new CompanyVO();
        BeanUtils.copyProperties(company, vo);
        return vo;
    }

    private void fillLogoUrl(CompanyVO vo) {
        if (vo.getLogoId() != null) {
            try {
                Result<String> previewResult = fileServiceClient.getPreviewUrl(vo.getLogoId());
                if (previewResult != null && previewResult.isSuccess()) {
                    vo.setLogoUrl(previewResult.getData());
                }
            } catch (Exception e) {
                LogUtils.warn(CompanyServiceImpl.class, "获取公司logo URL失败: " + e.getMessage());
            }
        }
    }

    private void fillLogoUrls(List<CompanyVO> vos) {
        List<Long> logoIds = vos.stream()
                .map(CompanyVO::getLogoId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (!logoIds.isEmpty()) {
            try {
                Result<Map<Long, String>> previewResult = fileServiceClient.getPreviewUrls(logoIds);
                if (previewResult != null && previewResult.isSuccess() && previewResult.getData() != null) {
                    Map<Long, String> urlMap = previewResult.getData();
                    for (CompanyVO vo : vos) {
                        if (vo.getLogoId() != null && urlMap.containsKey(vo.getLogoId())) {
                            vo.setLogoUrl(urlMap.get(vo.getLogoId()));
                        }
                    }
                }
            } catch (Exception e) {
                LogUtils.error(CompanyServiceImpl.class, "批量获取公司logo URL失败: " + e.getMessage());
            }
        }
    }
}
