package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("database_tables")
public class DatabaseTable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String ipPort;

    private String operator;

    @TableField("`database`")
    private String database;

    private String tableName;

    private String relatedTables;

    private String description;

    private String remark;

    private String userDescription;

    private String tableStructure;

    private String createSql;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableLogic
    private LocalDateTime deletedAt;
}