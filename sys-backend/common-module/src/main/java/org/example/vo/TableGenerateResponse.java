package org.example.vo;

import lombok.Data;
import org.example.entity.TableField;

import java.util.List;

/**
 * 表生成接口响应结果
 * 返回给前端的统一响应格式
 */
@Data
public class TableGenerateResponse {

    /**
     * 是否可以创建表
     * true: 可以生成表结构和SQL
     * false: 无法生成，返回AI建议
     */
    private Boolean canCreate;

    /**
     * AI建议/提示信息
     * 当canCreate=false时，包含详细的补充建议（由校验智能体返回，需要显示给用户）
     * 当canCreate=true时，为null（前端不需要显示）
     */
    private String aiSuggestions;

    /**
     * 表名
     * 当canCreate=true时，AI生成的表名
     * 当canCreate=false时，为null
     */
    private String tableName;

    /**
     * 表描述
     * 当canCreate=true时，AI生成的表描述（表的注释/说明）
     * 当canCreate=false时，为null
     */
    private String tableDescription;

    /**
     * 表结构数组
     * 当canCreate=true时，包含所有字段的详细信息
     * 当canCreate=false时，为null
     */
    private List<TableField> tableStructure;

    /**
     * 完整的MySQL建表语句
     * 当canCreate=true时，包含可执行的CREATE TABLE语句
     * 当canCreate=false时，为null
     */
    private String createSql;
}
