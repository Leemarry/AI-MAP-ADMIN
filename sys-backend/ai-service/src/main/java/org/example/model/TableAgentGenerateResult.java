package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.entity.TableField;

import java.util.List;

/**
 * SQL生成智能体输出结果
 * 用于 sql_generate_agent 的结构化输出
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableAgentGenerateResult {

    /**
     * 是否可以创建表
     * 固定为true，表示可以生成建表语句
     */
    @JsonProperty("canCreate")
    @Schema(description = "是否可以创建表，固定为true，表示可以生成建表语句")
    private Boolean canCreate;

    /**
     * 提示信息
     * 当生成成功时，可以是"生成成功"或为空（前端不需要显示）
     * 此字段不影响实际的表结构和SQL生成结果
     */
    @JsonProperty("message")
    @Schema(description = "提示信息，当生成成功时可以是'生成成功'或为空，前端不需要显示")
    private String message;

    /**
     * AI生成的表名
     * 根据用户描述智能推断的表名
     */
    @JsonProperty("tableName")
    @Schema(description = "AI生成的表名，根据用户描述智能推断")
    private String tableName;

    /**
     * AI生成的表描述
     * AI根据用户描述生成的表注释/说明
     */
    @JsonProperty("tableDescription")
    @Schema(description = "AI生成的表描述，根据用户描述生成的表注释/说明")
    private String tableDescription;

    /**
     * 表结构数组
     * 包含所有字段的详细信息（字段名、类型、长度、主键、自增、注释）
     */
    @JsonProperty("tableStructure")
    @Schema(description = "表结构数组，包含所有字段的详细信息（字段名、类型、长度、主键、自增、注释）")
    private List<TableField> tableStructure;

    /**
     * 完整的MySQL建表语句
     * 包含CREATE TABLE语句，可直接执行
     */
    @JsonProperty("createSql")
    @Schema(description = "完整的MySQL建表语句，包含CREATE TABLE语句，可直接执行")
    private String createSql;
}
