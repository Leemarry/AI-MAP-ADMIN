package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 信息校验智能体输出结果
 * 用于 table_check_agent 的结构化输出
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableAgentCheckResult {

    /**
     * 是否可以创建表
     * true: 信息充足，可以进入SQL生成智能体
     * false: 信息不足，需要返回AI建议
     */
    @JsonProperty("canCreate")
    @Schema(description = "是否可以创建表，true: 信息充足可以进入SQL生成智能体，false: 信息不足需要返回AI建议")
    private Boolean canCreate;

    /**
     * 提示信息或AI建议
     * 当canCreate=false时，包含详细的补充建议（需要返回给前端显示）
     * 当canCreate=true时，固定为"信息完整"
     */
    @JsonProperty("message")
    @Schema(description = "提示信息或AI建议，当canCreate=false时包含详细的补充建议，当canCreate=true时固定为'信息完整'")
    private String message;

    /**
     * 生成的SQL语句
     * 仅当canCreate=true时有值，否则为空
     */
    @JsonProperty("createSql")
    @Schema(description = "生成的SQL语句，仅当canCreate=true时有值")
    private String createSql;
}
