# 表结构与SQL生成智能体配置（SpringBoot + 阿里AI Agent）

基于你提供的AgentConfig代码，修改并创建「表结构与SQL生成智能体」，核心功能：接收表相关表单参数（IP、库名、表名等），自动生成数据库表结构、创建SQL语句，适配后台管理系统表管理页面的新增表单回填需求，可直接集成到现有项目。

---

## 一、智能体核心功能说明

该智能体替代原有地图智能助手，专注于数据库表结构与SQL生成，核心能力如下：

- 接收前端传入的表基础信息（IP:端口、库名、表名、运营商、关联表、表描述等）；

- 自动分析表描述，生成合理的表结构（字段名、字段类型、主键、非空约束等）；

- 生成标准的SQL创建语句（CREATE TABLE），适配MySQL语法；

- 支持将生成的表结构、SQL语句及优化后的表信息返回给前端，用于表单回填；

- 保留原有Redis持久化、Hook增强、技能注册等特性，确保可扩展性。

---

## 二、完整配置代码（AgentConfig.java）

```java
AgentConfig.javapackage org.example.config;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.hook.Hook;
import com.alibaba.cloud.ai.graph.agent.hook.skills.SkillsAgentHook;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import com.alibaba.cloud.ai.graph.skills.registry.SkillRegistry;
import com.alibaba.cloud.ai.graph.skills.registry.classpath.ClasspathSkillRegistry;
import org.example.hook.MemoryTrimmingHook;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class AgentConfig {

    @Autowired
    private RedissonClient redissonClient;

    /**
     * 核心智能体：表结构与SQL生成智能体（用于后台表管理页面新增表单回填）
     * 接收表基础信息，生成表结构、创建SQL，返回给前端用于表单回填
     */
    @Bean(name = "tableSqlGenerateAgent")
    public ReactAgent tableSqlGenerateAgent(@Qualifier("qwenChatModel") ChatModel chatModel, ToolCallbackProvider toolCallbackProvider) {

        // 技能注册：扫描classpath下skills目录，可扩展表结构生成、SQL优化等技能
        SkillRegistry skillRegistry = ClasspathSkillRegistry.builder()
                .classpathPath("skills") // 可在此目录下添加表结构生成、SQL校验等自定义技能
                .build();

        // 技能Hook：关联技能注册器，使智能体可调用相关技能
        SkillsAgentHook skillsHook = SkillsAgentHook.builder()
                .skillRegistry(skillRegistry)
                .build();

        // 内存修剪Hook：保留原有内存优化特性
        MemoryTrimmingHook memoryTrimmingHook = new MemoryTrimmingHook();

        // Redis持久化：保存智能体运行状态、生成的表结构/SQL等数据
        RedisSaver redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .build();

        // 注册Hook：整合技能Hook和内存优化Hook
        List&lt;Hook&gt; hooks = new ArrayList<>();
        hooks.add(skillsHook);
        hooks.add(memoryTrimmingHook);

        // 构建智能体，指定核心能力和指令
        return ReactAgent.builder()
                .name("table_sql_generate_agent") // 智能体名称，唯一标识
                .model(chatModel) // 关联千问聊天模型，用于生成表结构和SQL
                .description("专业的数据库表结构与SQL生成智能助手，接收表基础信息，自动生成标准表结构和创建SQL语句，适配后台管理系统表管理需求。")
                .instruction("你是一个专业的数据库表结构与SQL生成智能助手，严格遵循以下规则处理用户需求：\n" +
                        "1. 接收参数：IP:端口、运营商、库名、表名、关联表、本表描述、用户备注，核心参考「本表描述」生成表结构；\n" +
                        "2. 表结构生成规则：\n" +
                        "   - 必须包含主键（id，bigint类型，自增）；\n" +
                        "   - 字段类型合理（如描述类用varchar，时间用timestamp，数量用int/bigint）；\n" +
                        "   - 关键字段（如库名、表名、关联表）与传入参数保持一致，关联表以逗号分隔存储；\n" +
                        "   - 生成表结构JSON格式（key为字段名，value为字段类型+约束，示例：{\"id\":\"bigint primary key auto_increment\",\"username\":\"varchar(50) not null\"}）；\n" +
                        "3. SQL生成规则：\n" +
                        "   - 生成标准MySQL CREATE TABLE语句，包含字段名、类型、约束、注释；\n" +
                        "   - 表名、字段名符合数据库命名规范（小写，下划线分隔）；\n" +
                        "   - 注释清晰（表注释为「本表描述」，字段注释贴合字段含义）；\n" +
                        "4. 返回结果要求：\n" +
                        "   - 回填字段：优化并返回IP:端口、运营商、库名、表名、关联表（保持原参数，可优化格式）；\n" +
                        "   - 表结构：JSON格式，清晰可解析，供前端展示；\n" +
                        "   - 创建SQL：完整可执行，高亮显示无语法错误；\n" +
                        "5. 若传入参数不完整（如未填本表描述），需提示补充必要信息，不随意生成无效内容。")
                .tools(toolCallbackProvider.getToolCallbacks()) // 关联工具回调，支持扩展技能调用
                .hooks(hooks) // 关联Hook，增强智能体功能
                .saver(redisSaver) // 持久化，避免重复生成，提升性能
                .build();
    }

    /**
     * 备用智能体：简化版表SQL生成智能体（无工具回调，可根据需求启用）
     */
    @Bean(name = "tableSqlSimpleAgent")
    public ReactAgent tableSqlSimpleAgent(@Qualifier("qwenChatModel") ChatModel chatModel) {

        SkillRegistry skillRegistry = ClasspathSkillRegistry.builder()
                .classpathPath("skills")
                .build();

        SkillsAgentHook skillsHook = SkillsAgentHook.builder()
                .skillRegistry(skillRegistry)
                .build();

        MemoryTrimmingHook memoryTrimmingHook = new MemoryTrimmingHook();

        RedisSaver redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .build();

        List&lt;Hook&gt; hooks = new ArrayList<>();
        hooks.add(skillsHook);
        hooks.add(memoryTrimmingHook);

        return ReactAgent.builder()
                .name("table_sql_simple_agent")
                .model(chatModel)
                .description("简化版表结构与SQL生成助手，专注于快速生成基础表结构和SQL，无额外工具依赖。")
                .instruction("你是简化版表结构与SQL生成助手，接收表基础信息（IP:端口、库名、表名、表描述），生成基础表结构和MySQL创建SQL，规则如下：\n" +
                        "1. 必含主键id（bigint auto_increment primary key）；\n" +
                        "2. 表结构JSON简洁，字段类型合理；\n" +
                        "3. SQL语句无语法错误，包含表注释和字段注释；\n" +
                        "4. 直接返回回填字段、表结构JSON、创建SQL，无需多余提示。")
                .hooks(hooks)
                .saver(redisSaver)
                .build();
    }

}

```

---

## 三、关键配置说明（适配表管理页面需求）

### 1. 智能体核心适配点

- 智能体名称：`table_sql_generate_agent`（唯一标识，前端调用时需对应）；

- 指令设计：严格贴合后台表管理页面的新增表单字段，确保生成的内容可直接回填到表单（IP:端口、库名、表名等与前端表单字段一致）；

- 返回格式：明确要求返回「回填字段、表结构JSON、创建SQL」，与前端新增表单的特殊交互逻辑完全匹配（点击图标调用接口，回填表单）。

### 2. 技能扩展说明

在`classpath:skills`目录下可添加自定义技能，扩展智能体能力，推荐新增以下技能（适配需求）：

- TableStructureGenerateSkill：专门处理表结构生成，优化字段类型、约束逻辑；

- SqlValidateSkill：校验生成的SQL语句语法，确保可直接执行；

- ParamCheckSkill：校验前端传入的表单参数，提示缺失的必要信息（如本表描述）。

### 3. 与前端对接说明

前端新增表单点击「效果预览」图标时，调用该智能体接口，传入参数格式如下（与Mock数据结构一致）：

```JSON
{
  "ipPort": "192.168.1.100:3306",
  "isp": "电信",
  "dbName": "user_db",
  "tableName": "t_user",
  "relationTables": "t_user_role,t_role",
  "tableDesc": "用户基础信息表",
  "remark": "业务主表，包含账号、手机号、创建时间"
}

```

智能体返回结果，前端直接回填到表单，同时展示表结构和SQL语句，供用户确认后提交。

---

## 四、使用注意事项

1. 确保千问聊天模型（qwenChatModel）已正确配置，可正常调用；

2. RedissonClient需配置Redis连接，确保智能体运行状态可持久化；

3. 若无需备用智能体（tableSqlSimpleAgent），可删除该Bean，避免冗余；

4. 后续可根据实际需求，修改instruction中的表结构生成规则、SQL语法（适配其他数据库）；

5. 前端调用时，需指定智能体名称（tableSqlGenerateAgent），确保请求正确路由到该智能体。

---

## 五、AI开发任务总结（直接复制给AI）

请基于上述配置，完成以下开发：

1. 完善AgentConfig配置，确保tableSqlGenerateAgent、tableSqlSimpleAgent可正常启动，无依赖报错；

2. 在classpath:skills目录下，开发TableStructureGenerateSkill、SqlValidateSkill两个核心技能，实现表结构生成和SQL校验；

3. 编写接口层代码，接收前端表单参数，调用tableSqlGenerateAgent，返回回填字段、表结构JSON、创建SQL；

4. 适配后台管理系统表管理页面的新增表单交互，确保接口返回数据可直接用于表单回填和展示；

5. 提供测试用例，验证智能体生成的表结构、SQL语句正确性，以及接口调用稳定性。
> （注：文档部分内容可能由 AI 生成）