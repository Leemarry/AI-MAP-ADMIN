package org.example.agent;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.SequentialAgent;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import org.example.model.TableAgentCheckResult;
import org.example.model.TableAgentGenerateResult;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 数据库表创建相关智能体配置
 * 包含：信息校验智能体、SQL生成智能体、工作流编排
 */
@Configuration
public class TableAgentConfig {

    @Autowired
    @Qualifier("redissonClient")
    private RedissonClient redissonClient;

    /**
     * 信息校验智能体
     * 职责：判断用户输入是否足够生成表结构
     */
    @Bean(name = "tableCheckAgent")
    public ReactAgent tableCheckAgent(@Qualifier("qwenChatModel") ChatModel chatModel) {
        RedisSaver redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .build();

        return ReactAgent.builder()
                .name("table_check_agent")
                .model(chatModel)
                .outputType(TableAgentCheckResult.class)
                .outputKey("check_result")
                .instruction("你是建表信息校验专家。输入：用户提供的表名、表描述和用户自然语言描述。任务：判断是否包含足够的信息来生成表结构（至少需要表名或相关描述，以及至少1个字段名+字段类型）。输出要求：- 信息不足：返回 canCreate=false，message给出详细的AI建议，告诉用户需要补充哪些信息。- 信息充足：返回 canCreate=true，message=\"信息完整\"，createSql暂时为空。只返回JSON格式，不要其他解释。")
                .saver(redisSaver)
                .includeContents(true)
                .returnReasoningContents(false)
                .build();
    }

    /**
     * SQL生成智能体
     * 职责：根据用户输入生成MySQL建表语句和表结构
     */
    @Bean(name = "sqlGenerateAgent")
    public ReactAgent sqlGenerateAgent(@Qualifier("qwenChatModel") ChatModel chatModel) {
        RedisSaver redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .build();

        return ReactAgent.builder()
                .name("sql_generate_agent")
                .model(chatModel)
                .inputType(org.example.dto.TableGenerateRequest.class)
                .outputType(TableAgentGenerateResult.class)
                .outputKey("generate_result")
                .instruction("你是SQL生成专家。输入：用户提供的表名、表描述、关联表列表和用户自然语言描述：{input}。任务：根据用户输入生成标准的MySQL CREATE TABLE语句和表结构。重要要求：1. 如果有关联表，需要生成对应的外键字段（如关联表名为user，则生成user_id字段），外键字段类型为BIGINT，允许NULL；2. 字段类型合理选择；3. 主键清晰标注；4. 非空约束正确设置；5. 表结构包含field（字段名）、type（类型）、length（长度）、isPrimaryKey（是否主键）、isAutoIncrement（是否自增）、comment（注释）；6. 只返回合法SQL和表结构，不解释。输出：canCreate=true，message=\"生成成功\"，tableName为表名，tableDescription为表描述，tableStructure为表结构数组（包含外键字段），createSql为完整的建表语句（包含外键约束）。")
                .saver(redisSaver)
                .includeContents(false)
                .returnReasoningContents(true)
                .build();
    }

    /**
     * 表创建工作流
     * 编排：先执行信息校验智能体，再执行SQL生成智能体
     */
    @Bean(name = "tableCreateWorkflow")
    public SequentialAgent tableCreateWorkflow(
            @Qualifier("tableCheckAgent") ReactAgent tableCheckAgent,
            @Qualifier("sqlGenerateAgent") ReactAgent sqlGenerateAgent) {

        return SequentialAgent.builder()
                .name("table_create_workflow")
                .description("表创建SQL生成工作流：先校验信息，再生成SQL")
                .subAgents(List.of(tableCheckAgent, sqlGenerateAgent))
                .build();
    }
}
