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
            @Qualifier("doubaoChatModel") ChatModel doubaoChatModel) {
        return new DynamicAgentFactory(doubaoChatModel, chatRedissonClient);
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

        ToolCallback[]  baiduBaikeToolCallbacks = MethodToolCallbackProvider.builder().toolObjects(new BaiduBaikeTool()).build().getToolCallbacks();
        for (ToolCallback callback :baiduBaikeToolCallbacks ) {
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

        return ReactAgent.builder()
                .name("chat_mcp_agent")
                .model(chatModel)
                .description("一个多功能的通用智能助手，能够回答各类问题、辅助完成复杂任务")
                .instruction("你是一个友好、专业的通用智能助手。请根据用户需求选择合适的工具或技能来回答问题。\n")
                .methodTools(weatherTools, timeTools)
                .hooks(hooks)
                .saver(baseRedisSaver)
                .returnReasoningContents(true)
                .enableLogging(true)
                .chatOptions(DashScopeChatOptions.builder()
                        .enableThinking(true)           // 开启思考）
//                        .thinkingBudget(2000)          // 思考token预算（可选）
                        .build())
                .build();
        // DeepSeek v3.1 不能同时开 thinking + 函数调用！
    }
}
