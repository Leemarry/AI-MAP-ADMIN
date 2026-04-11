package org.example.vo;

import lombok.Data;
import org.example.entity.TableField;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DatabaseTableVO {
    
    private Long id;
    
    private String ipPort;
    
    private String operator;
    
    private String database;
    
    private String tableName;
    
    private List<String> relatedTables;
    
    private String description;
    
    private String remark;
    
    private String userDescription;
    
    private List<TableField> tableStructure;
    
    private String createSql;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
