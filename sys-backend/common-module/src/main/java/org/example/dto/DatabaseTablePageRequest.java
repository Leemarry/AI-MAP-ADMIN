package org.example.dto;

import lombok.Data;

@Data
public class DatabaseTablePageRequest {
    
    private Integer page = 1;
    
    private Integer size = 10;
    
    private String ipPort;
    
    private String description;
    
    private String tableName;
    
    private String database;
}
