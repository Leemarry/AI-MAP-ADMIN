package org.example.agent;


import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.hook.skills.SkillsAgentHook;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.skills.registry.SkillRegistry;
import com.alibaba.cloud.ai.graph.skills.registry.classpath.ClasspathSkillRegistry;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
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
public class MapAgentConfig {

    @Autowired
    private RedissonClient redissonClient;


    /**
     * 信息校验智能体
     * 职责：判断用户输入是否与地图信息匹配  无关就提示用户重新输入
     */



    /**
     * geojson校验智能体
     *  校验JSON格式 返回正正确的JSON
     */




    @Bean(name = "GaodeMcpAgent")
    public ReactAgent myAgent(@Qualifier("qwenChatModel") ChatModel chatModel,ToolCallbackProvider toolCallbackProvider) {

        SkillRegistry skillRegistry = ClasspathSkillRegistry.builder()
                .classpathPath("skills")
                .build();

        SkillsAgentHook skillsHook = SkillsAgentHook.builder()
                .skillRegistry(skillRegistry)
                .build();

        return ReactAgent.builder()
                .name("gaode_mcp_agent")
                .model(chatModel)
                .description("一个多功能智能助手，能回答问题、查询天气、地图导航和时间计算")
                .instruction("你是一个友好的智能助手，拥有以下能力：\n" +
                        "1. 地图相关：获取坐标、计算距离、地址查询、POI搜索、路径规划、交通状况、地理编码\n" +
                        "2. 天气查询：获取指定城市的天气信息\n" +
                        "3. 时间工具：获取当前时间、计算日期差\n" +
                        "请根据用户需求选择合适的工具或技能来回答问题。")
                .tools(toolCallbackProvider.getToolCallbacks())
                .saver(new MemorySaver())
                .hooks(List.of(skillsHook))
                .build();
    }

}
