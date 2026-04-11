package org.example.dto;

import lombok.Data;

import java.util.List;

@Data
public class TableGenerateRequest {

    private String tableName;

    private String tableDescription;

    private List<String> relatedTables;

    private String userDescription;
}
