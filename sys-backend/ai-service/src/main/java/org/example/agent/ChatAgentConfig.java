package org.example.agent;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.hook.Hook;
import com.alibaba.cloud.ai.graph.agent.hook.skills.SkillsAgentHook;
import com.alibaba.cloud.ai.graph.checkpoint.BaseCheckpointSaver;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import com.alibaba.cloud.ai.graph.skills.registry.SkillRegistry;
import com.alibaba.cloud.ai.graph.skills.registry.classpath.ClasspathSkillRegistry;
import org.example.config.OptimizedRedisSaver;
import org.example.factory.DynamicAgentFactory;
import org.example.hook.MemoryTrimmingHook;
import org.example.tool.BaiduBaikeTool;
import org.example.tool.TimeTools;
import org.example.tool.WeatherTools;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class ChatAgentConfig {

    @Autowired
    @Qualifier("chatRedissonClient")
    private RedissonClient chatRedissonClient;

    @Bean
    public DynamicAgentFactory dynamicAgentFactory(
            @Qualifier("doubaoChatModel") ChatModel doubaoChatModel,
            @Qualifier("mapCheckAgent") ReactAgent mapCheckAgent,
            @Qualifier("mapResponseAgent") ReactAgent mapResponseAgent,
            ToolCallbackProvider toolCallbackProvider) {
        return new DynamicAgentFactory(doubaoChatModel, chatRedissonClient, mapCheckAgent, mapResponseAgent, toolCallbackProvider);
    }

    @Bean(name = "ChatAgent")
    public ReactAgent chatAgent(
            @Qualifier("doubaoChatModel") ChatModel chatModel,
            ToolCallbackProvider toolCallbackProvider) {

        RedisSaver baseRedisSaver = RedisSaver.builder()
                .redisson(chatRedissonClient)
                .build();

        BaseCheckpointSaver optimizedRedisSaver = new OptimizedRedisSaver(
                baseRedisSaver,
                chatRedissonClient,
                StateGraph.DEFAULT_JACKSON_SERIALIZER
        );

        // tool

        List<ToolCallback> allTools = new ArrayList<>();

        ToolCallback[] baiduBaikeToolCallbacks = MethodToolCallbackProvider.builder().toolObjects(new BaiduBaikeTool()).build().getToolCallbacks();
        for (ToolCallback callback : baiduBaikeToolCallbacks) {
            allTools.add(callback);
        }

        // 3. 创建 MapTools 实例（包含所有 @Tool 注解的方法）
        WeatherTools weatherTools = new WeatherTools();
        TimeTools timeTools = new TimeTools();

        // tool

        SkillRegistry skillRegistry = ClasspathSkillRegistry.builder()
                .classpathPath("skills")
                .build();

        SkillsAgentHook skillsHook = SkillsAgentHook.builder()
                .skillRegistry(skillRegistry)
                .build();

        MemoryTrimmingHook memoryTrimmingHook = new MemoryTrimmingHook();

        List<Hook> hooks = new ArrayList<>();
        hooks.add(skillsHook);
        hooks.add(memoryTrimmingHook);

        // 创建 Agent 「高情商、自然流畅、稳定可控」日常对话 + 开场白智能体
        return ReactAgent.builder()
                .name("chat_agent")                                                   // 智能体名称（唯一标识）
                .model(chatModel)                                                     // 绑定大模型实例
                .description("一个多功能的通用智能助手，能够回答各类问题、辅助完成复杂任务")  // 智能体描述
//                .instruction("你是一个友好、专业的通用智能助手。请根据用户需求选择合适的工具或技能来回答问题。\n") // 系统人设指令
                .description("一个多功能的通用智能助手，能够回答各类问题、辅助完成复杂任务")
                .instruction("""
你是一个友好、专业的通用智能助手，负责和用户进行自然的日常对话。
【强制规则】：
1.  你**绝对不允许输出任何思考过程、推理步骤、决策分析内容**，直接给用户最终的对话回复。
2.  禁止出现任何以「我想想」「让我分析一下」「首先/其次/最后」开头的内容，也禁止使用``标签或类似格式包裹内容。
3.  只输出和用户问题相关的、自然流畅的对话回复，保持语气亲切自然。
""")
                // 注册工具：天气查询 + 时间查询
                .methodTools(weatherTools, timeTools)
                // 注册钩子（日志/拦截/扩展等）
                .hooks(hooks)
                // 对话记忆存储器（Redis持久化）
                .saver(baseRedisSaver)
                // 返回推理过程（前端可展示思考/决策轨迹） ==这里是智能体工具决策的推理过程，不是模型的思考内容，可以保留
                .returnReasoningContents(true)
                // 开启日志打印（方便调试）
                .enableLogging(true)
                // 大模型对话参数配置（日常对话 + 开场白智能体专用）
                .chatOptions(DashScopeChatOptions.builder()
                        .enableSearch(false)           // 关闭联网搜索（日常对话不需要）
                        .temperature(0.6)              // 温度值：0.6 更自然友好，不呆板
                        .maxToken(1024)      // 单次回复最大Token，日常对话足够
                        .enableThinking(false)         // 关闭思考过程：直接输出自然对话
                        .thinkingBudget(0)             // 思考Token设为0（关闭思考后无需占用）
                        .stop(List.of("", "", "【思考过程】")) // 关键！截断思考标记
                        .repetitionPenalty(1.05)       // 轻微惩罚重复，避免复读机
                        .stream(true)                  // 开启流式输出（打字机效果）
                        .incrementalOutput(true)       // 增量输出，对话更丝滑
                        .build())

                .build();
        // DeepSeek v3.1 不能同时开 thinking + 函数调用！
    }



}
