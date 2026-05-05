package org.example.factory;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.agent.Agent;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.SequentialAgent;
import com.alibaba.cloud.ai.graph.agent.hook.Hook;
import com.alibaba.cloud.ai.graph.agent.hook.skills.SkillsAgentHook;
import com.alibaba.cloud.ai.graph.checkpoint.BaseCheckpointSaver;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import com.alibaba.cloud.ai.graph.skills.registry.SkillRegistry;
import com.alibaba.cloud.ai.graph.skills.registry.classpath.ClasspathSkillRegistry;
import org.example.config.OptimizedRedisSaver;
import org.example.enums.ExpertMode;
import org.example.hook.MemoryTrimmingHook;
import org.example.model.chat.ChatMetadata;
import org.example.tool.BaiduBaikeTool;
import org.example.tool.BingImageTool;
import org.example.tool.TimeTools;
import org.example.tool.WeatherTools;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * 动态智能体工厂
 * 根据 ChatMetadata 动态创建 ReactAgent，支持扩展新工具
 *
 * 扩展指南：
 * 1. 添加工具：在 ChatMetadata 中添加新字段，在 registerTools 方法中添加对应工具注册逻辑
 * 2. 添加 RAG：在 registerTools 方法中添加 RAG 工具注册逻辑
 */
public class DynamicAgentFactory {

    private static final Logger log = LoggerFactory.getLogger(DynamicAgentFactory.class);

    private final ChatModel chatModel;
    private final RedissonClient chatRedissonClient;
    private final ReactAgent mapCheckAgent;
    private final ReactAgent mapResponseAgent;
    private final ToolCallbackProvider toolCallbackProvider;

    public DynamicAgentFactory(ChatModel chatModel, RedissonClient chatRedissonClient,
                               ReactAgent mapCheckAgent, ReactAgent mapResponseAgent,
                               ToolCallbackProvider toolCallbackProvider) {
        this.chatModel = chatModel;
        this.chatRedissonClient = chatRedissonClient;
        this.mapCheckAgent = mapCheckAgent;
        this.mapResponseAgent = mapResponseAgent;
        this.toolCallbackProvider = toolCallbackProvider;
    }

    /**
     * 根据元信息创建智能体
     */
    public Agent createAgent(ChatMetadata metadata) {
        if (metadata == null) {
            metadata = new ChatMetadata();
        }

        if (metadata.getExpertMode() == ExpertMode.MAP_MASTER) {
            return SequentialAgent.builder()
                    .name("map_master_workflow")
                    .description("地图大师工作流：先校验输入是否地图相关，再生成响应")
                    .subAgents(List.of(mapCheckAgent, mapResponseAgent))
                    .build();
        }

        RedisSaver baseRedisSaver = RedisSaver.builder()
                .redisson(chatRedissonClient)
                .build();

        BaseCheckpointSaver optimizedRedisSaver = new OptimizedRedisSaver(
                baseRedisSaver,
                chatRedissonClient,
                StateGraph.DEFAULT_JACKSON_SERIALIZER
        );

        List<ToolCallback> tools = registerTools(metadata);
        List<Hook> hooks = registerHooks();

        DashScopeChatOptions optionsBuilder = DashScopeChatOptions.builder()
                .enableThinking(Boolean.TRUE.equals(metadata.getThinking())).build();

        return ReactAgent.builder()
                .name("chat_dynamic_agent")
                .model(chatModel)
                .description("一个多功能的通用智能助手，能够回答各类问题、辅助完成复杂任务")
                .instruction("你是一个友好、专业的通用智能助手。请根据用户需求选择合适的工具或技能来回答问题。\n")
                 .tools(tools)
                .hooks(hooks)
                .saver(baseRedisSaver)
                .returnReasoningContents(true)
                .enableLogging(true)
                .chatOptions(optionsBuilder)
                .build();
    }

    /**
     * 注册工具列表
     * 扩展新工具时，在此方法中添加对应逻辑
     */
    private List<ToolCallback> registerTools(ChatMetadata metadata) {
        List<ToolCallback> tools = new ArrayList<>();

        // 基础工具（始终加载）
        WeatherTools weatherTools = new WeatherTools();
        TimeTools timeTools = new TimeTools();

        // 将基础工具添加到列表
        for (ToolCallback callback : MethodToolCallbackProvider.builder()
                .toolObjects(weatherTools).build().getToolCallbacks()) {
            tools.add(callback);
        }
        for (ToolCallback callback : MethodToolCallbackProvider.builder()
                .toolObjects(timeTools).build().getToolCallbacks()) {
            tools.add(callback);
        }

        // 百度百科工具（根据开关决定是否加载）
        if (Boolean.TRUE.equals(metadata.getBaiduBaike())) {
            log.info("加载百度百科工具");
            for (ToolCallback callback : MethodToolCallbackProvider.builder()
                    .toolObjects(new BaiduBaikeTool()).build().getToolCallbacks()) {
                tools.add(callback);
            }
            log.info("加载必应图片工具");
            for (ToolCallback callback : MethodToolCallbackProvider.builder()
                    .toolObjects(new BingImageTool()).build().getToolCallbacks()) {
                tools.add(callback);
            }
        }

        // 必应图片工具（根据开关决定是否加载）
        if (Boolean.TRUE.equals(metadata.getBingImage())) {
            log.info("加载必应图片工具");
            for (ToolCallback callback : MethodToolCallbackProvider.builder()
                    .toolObjects(new BingImageTool()).build().getToolCallbacks()) {
                tools.add(callback);
            }
        }

        if (metadata.getExpertMode() == ExpertMode.MAP_MASTER) {
            log.info("加载高德 MCP 工具");
            tools.addAll(List.of(toolCallbackProvider.getToolCallbacks()));
        }

        // 扩展点：RAG 系统库查询
        // if (Boolean.TRUE.equals(metadata.getRagQuery())) {
        //     log.info("加载 RAG 查询工具");
        //     // 添加 RAG 工具
        // }

        log.info("共加载 {} 个工具", tools.size());
        return tools;
    }

    /**
     * 注册 Hooks
     */
    private List<Hook> registerHooks() {
        List<Hook> hooks = new ArrayList<>();

        SkillRegistry skillRegistry = ClasspathSkillRegistry.builder()
                .classpathPath("skills")
                .build();

        SkillsAgentHook skillsHook = SkillsAgentHook.builder()
                .skillRegistry(skillRegistry)
                .build();

        MemoryTrimmingHook memoryTrimmingHook = new MemoryTrimmingHook();

        hooks.add(skillsHook);
        hooks.add(memoryTrimmingHook);

        return hooks;
    }
}
