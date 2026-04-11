package org.example.entity;

import lombok.Data;

@Data
public class TableField {
    
    private String field;
    
    private String type;
    
    private String length;
    
    private Boolean isPrimaryKey;
    
    private Boolean isAutoIncrement;
    
    private String comment;
}
