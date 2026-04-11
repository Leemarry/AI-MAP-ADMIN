package org.example.config;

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

    @Bean(name = "myAgent")
    public ReactAgent myAgent(@Qualifier("qwenChatModel") ChatModel chatModel , ToolCallbackProvider toolCallbackProvider) {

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

        List<Hook> hooks = new ArrayList<>();
        hooks.add(skillsHook);
        hooks.add(memoryTrimmingHook);

        return ReactAgent.builder()
                .name("map_agent")
                .model(chatModel)
                .description("专业的地图智能助手，支持POI搜索、路径规划和行程规划")
                .instruction("你是一个专业的地图智能助手，拥有以下能力：\n" +
                        "1. POI搜索：查找餐厅、酒店、景点等各类兴趣点\n" +
                        "2. 路径规划：支持驾车、步行、公交等多种出行方式\n" +
                        "3. 行程规划：制定完整的旅行或出行计划\n" +
                        "请根据用户需求选择合适的技能来回答问题。")
                .tools(toolCallbackProvider.getToolCallbacks())
                .hooks(hooks)
                .saver(redisSaver)
                .build();
    }


    @Bean(name = "qwenAgent")
    public ReactAgent qwenAgent(@Qualifier("qwenChatModel") ChatModel chatModel) {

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

        List<Hook> hooks = new ArrayList<>();
        hooks.add(skillsHook);
        hooks.add(memoryTrimmingHook);

        return ReactAgent.builder()
                .name("map_agent")
                .model(chatModel)

                .description("专业的地图智能助手，支持POI搜索、路径规划和行程规划")
                .instruction("你是一个专业的地图智能助手，拥有以下能力：\n" +
                        "1. POI搜索：查找餐厅、酒店、景点等各类兴趣点\n" +
                        "2. 路径规划：支持驾车、步行、公交等多种出行方式\n" +
                        "3. 行程规划：制定完整的旅行或出行计划\n" +
                        "请根据用户需求选择合适的技能来回答问题。")
                .hooks(hooks)
                .saver(redisSaver)
                .build();
    }
}
