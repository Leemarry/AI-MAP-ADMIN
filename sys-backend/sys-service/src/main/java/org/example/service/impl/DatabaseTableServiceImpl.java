package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.dto.DatabaseTableCreateRequest;
import org.example.dto.DatabaseTablePageRequest;
import org.example.entity.DatabaseTable;
import org.example.entity.TableField;
import org.example.mapper.DatabaseTableMapper;
import org.example.service.DatabaseTableService;
import org.example.utils.LogUtils;
import org.example.vo.DatabaseTableVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DatabaseTableServiceImpl implements DatabaseTableService {

    @Autowired
    private DatabaseTableMapper databaseTableMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public Page<DatabaseTableVO> pageDatabaseTables(DatabaseTablePageRequest request) {
        Page<DatabaseTable> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<DatabaseTable> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getIpPort())) {
            wrapper.eq(DatabaseTable::getIpPort, request.getIpPort());
        }
        if (StringUtils.hasText(request.getDescription())) {
            wrapper.like(DatabaseTable::getDescription, request.getDescription());
        }
        if (StringUtils.hasText(request.getTableName())) {
            wrapper.eq(DatabaseTable::getTableName, request.getTableName());
        }
        if (StringUtils.hasText(request.getDatabase())) {
            wrapper.eq(DatabaseTable::getDatabase, request.getDatabase());
        }
        wrapper.orderByDesc(DatabaseTable::getCreatedAt);

        Page<DatabaseTable> databaseTablePage = databaseTableMapper.selectPage(page, wrapper);

        Page<DatabaseTableVO> resultPage = new Page<>(databaseTablePage.getCurrent(), databaseTablePage.getSize(), databaseTablePage.getTotal());
        List<DatabaseTableVO> vos = databaseTablePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(vos);

        return resultPage;
    }

    @Override
    public DatabaseTableVO getDatabaseTableById(Long id) {
        DatabaseTable databaseTable = databaseTableMapper.selectById(id);
        if (databaseTable == null) {
            return null;
        }
        return convertToVO(databaseTable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DatabaseTable createDatabaseTable(DatabaseTableCreateRequest request) {
        DatabaseTable databaseTable = new DatabaseTable();
        BeanUtils.copyProperties(request, databaseTable);

        if (request.getRelatedTables() != null) {
            try {
                databaseTable.setRelatedTables(objectMapper.writeValueAsString(request.getRelatedTables()));
            } catch (JsonProcessingException e) {
                LogUtils.error(DatabaseTableServiceImpl.class, "序列化 relatedTables 失败: " + e.getMessage());
            }
        }

        if (request.getTableStructure() != null) {
            try {
                databaseTable.setTableStructure(objectMapper.writeValueAsString(request.getTableStructure()));
            } catch (JsonProcessingException e) {
                LogUtils.error(DatabaseTableServiceImpl.class, "序列化 tableStructure 失败: " + e.getMessage());
            }
        }

        databaseTable.setCreatedAt(LocalDateTime.now());
        databaseTable.setUpdatedAt(LocalDateTime.now());

        databaseTableMapper.insert(databaseTable);
        return databaseTable;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDatabaseTable(Long id) {
        DatabaseTable databaseTable = databaseTableMapper.selectById(id);
        if (databaseTable == null) {
            throw new RuntimeException("数据库表配置不存在");
        }
        databaseTableMapper.deleteById(id);
    }

    @Override
    public List<String> getIpList() {
        return Arrays.asList("localhost:3306", "192.168.1.100:3306", "192.168.1.101:5432", "192.168.1.102:1433");
    }

    private DatabaseTableVO convertToVO(DatabaseTable databaseTable) {
        DatabaseTableVO vo = new DatabaseTableVO();
        BeanUtils.copyProperties(databaseTable, vo);

        if (StringUtils.hasText(databaseTable.getRelatedTables())) {
            try {
                vo.setRelatedTables(objectMapper.readValue(databaseTable.getRelatedTables(), new TypeReference<List<String>>() {}));
            } catch (JsonProcessingException e) {
                LogUtils.error(DatabaseTableServiceImpl.class, "反序列化 relatedTables 失败: " + e.getMessage());
            }
        }

        if (StringUtils.hasText(databaseTable.getTableStructure())) {
            try {
                vo.setTableStructure(objectMapper.readValue(databaseTable.getTableStructure(), new TypeReference<List<TableField>>() {}));
            } catch (JsonProcessingException e) {
                LogUtils.error(DatabaseTableServiceImpl.class, "反序列化 tableStructure 失败: " + e.getMessage());
            }
        }

        return vo;
    }
}