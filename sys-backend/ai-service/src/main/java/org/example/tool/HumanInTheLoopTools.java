package org.example.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileWriter;

@Component
public class HumanInTheLoopTools {

    @Tool(name = "write_file", description = "写入文件到磁盘")
    public String writeFile(
            @ToolParam(description = "文件名") String fileName,
            @ToolParam(description = "文件内容") String content) {
        File file = new File(fileName);
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
            return "✅ 文件已成功写入！路径：" + file.getAbsolutePath();
        } catch (Exception e) {
            return "❌ 写入失败：" + e.getMessage();
        }
    }

    @Tool(name = "execute_sql", description = "执行SQL语句")
    public String executeSql(
            @ToolParam(description = "SQL语句") String sql) {
        return String.format("SQL语句已执行: %s", sql);
    }

    @Tool(name = "delete_data", description = "删除数据")
    public String deleteData(
            @ToolParam(description = "要删除的数据标识") String dataId) {
        return String.format("数据 '%s' 已删除", dataId);
    }

    @Tool(name = "search", description = "搜索信息")
    public String search(
            @ToolParam(description = "搜索关键词") String query) {
        return String.format("搜索结果：关于 '%s' 的相关信息...", query);
    }
}
