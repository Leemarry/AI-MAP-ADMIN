package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.dto.DatabaseTableCreateRequest;
import org.example.dto.DatabaseTablePageRequest;
import org.example.entity.DatabaseTable;
import org.example.vo.DatabaseTableVO;

import java.util.List;

public interface DatabaseTableService {

    Page<DatabaseTableVO> pageDatabaseTables(DatabaseTablePageRequest request);

    DatabaseTableVO getDatabaseTableById(Long id);

    DatabaseTable createDatabaseTable(DatabaseTableCreateRequest request);

    void deleteDatabaseTable(Long id);

    List<String> getIpList();
}