# 可直接落地的「表创建SQL生成Agent」流程设计

基于 Spring AI Alibaba 三文档能力，我给你做**最简可落地流程**：先判断用户输入是否足够建表 → 信息不足返回建议 → 信息足够则输出标准 CREATE TABLE SQL。

---

## 一、整体流程（一步不丢）

1. **意图校验Agent**：判断用户输入是否包含**表名、字段名、字段类型、约束**等建表必要信息

2. **分支决策**

    - 信息不足 → 返回：当前提供信息不充足 + AI建议补充项

    - 信息充足 → 交给**SQL生成Agent**输出标准 CREATE TABLE SQL

3. **结构化输出**：固定 JSON / 直接 SQL 两种格式返回

---

## 二、架构选型（用文档里的官方模式）

- 主控制器：**SupervisorAgent**（多步骤循环路由，最适合）

- 子Agent1：**校验Agent**（判断信息是否充足）

- 子Agent2：**SQL生成Agent**（输出建表语句）

- 通信：**outputKey + 占位符 {input}** 传递上下文

- 输出控制：**结构化输出 outputType / outputSchema**

---

## 三、详细步骤设计

### 1. 定义结构化输出 POJO（类型安全）

```Java

// 建表结果输出
public class TableCreateResult {
    private boolean canCreate;       // 是否可建表
    private String message;          // 提示/建议
    private String createSql;        // 生成的SQL
    // getter/setter
}

// 建表必要信息
public class TableInfo {
    private String tableName;
    private List<ColumnInfo> columns;
    // getter/setter
}

public class ColumnInfo {
    private String name;
    private String type;
    private boolean primaryKey;
    private boolean notNull;
    // getter/setter
}
```

---

### 2. 第一步：校验Agent（判断能否建表）

作用：检查用户自然语言是否包含**表名、至少1个字段+类型**。

```Java

ReactAgent checkAgent = ReactAgent.builder()
    .name("table_check_agent")
    .model(chatModel)
    .instruction("""
        你是建表信息校验专家。
        输入：用户自然语言
        输出：判断是否包含【表名、至少1个字段名+字段类型】
        信息不足：返回 canCreate=false，给出建议
        信息充足：canCreate=true，message=信息完整
    """)
    .outputType(TableCreateResult.class)  // 结构化输出
    .outputKey("check_result")            // 给监督者用
    .build();
```

---

### 3. 第二步：SQL生成Agent（信息充足时执行）

作用：接收用户输入 → 生成标准 MySQL CREATE TABLE SQL。

```Java

ReactAgent sqlGenerateAgent = ReactAgent.builder()
    .name("sql_generate_agent")
    .model(chatModel)
    .instruction("""
        你是SQL生成专家。
        根据用户输入生成标准CREATE TABLE语句，字段类型合理、主键清晰。
        只返回合法SQL，不解释。
    """)
    .outputType(TableCreateResult.class)
    .outputKey("generate_result")
    .build();
```

---

### 4. 第三步：SupervisorAgent（总控路由）

这是**核心流程控制器**，根据校验结果走分支：

- 校验不通过 → 直接返回提示

- 校验通过 → 调用SQL生成Agent

```Java

SupervisorAgent supervisorAgent = SupervisorAgent.builder()
    .name("table_create_supervisor")
    .model(chatModel)
    .subAgents(List.of(checkAgent, sqlGenerateAgent))
    .systemPrompt("""
        你是流程监督者：
        1. 先执行 table_check_agent
        2. 若 check_result.canCreate = false → 返回结果，FINISH
        3. 若 true → 执行 sql_generate_agent，然后 FINISH
        只返回：Agent名称 或 FINISH
    """)
    .build();
```

---

### 5. 第四步：串成顺序工作流（对外入口）

把监督者放进 SequentialAgent，提供统一调用入口。

```Java

SequentialAgent tableCreateWorkflow = SequentialAgent.builder()
    .name("table_create_workflow")
    .subAgents(List.of(supervisorAgent))
    .build();
```

---

## 四、调用示例（用户输入）

```Java

// 情况1：信息不足
Optional<OverAllState> result1 = tableCreateWorkflow.invoke(
    "帮我建个用户表"
);
// 返回：canCreate=false，message="当前提供信息不充足，请补充：字段名、字段类型"

// 情况2：信息充足
Optional<OverAllState> result2 = tableCreateWorkflow.invoke(
    "建一个用户表，id int主键，name varchar(20)非空，age int"
);
// 返回：canCreate=true，createSql="CREATE TABLE user(...)"
```

---

## 五、关键特性（完全来自你给的文档）

- **结构化输出**：用 outputType 保证返回格式稳定

- **多Agent协作**：Supervisor 做流程控制，职责单一

- **状态传递**：outputKey + 占位符自动传参

- **错误友好**：信息不足直接返回建议，不抛错

- **可扩展**：加字段注释、引擎、索引只需加Agent

---

## 六、最简流程图（文字版）

用户输入 → **校验Agent** → 信息不足→返回提示  

　　　　　　　↓ 信息充足  

　　　　　**SQL生成Agent** → 返回CREATE TABLE SQL  

---

要不要我把上面流程**整理成一份可直接复制运行的完整Java代码**，包含依赖、配置、全类、启动入口？
> （注：文档部分内容可能由 AI 生成）