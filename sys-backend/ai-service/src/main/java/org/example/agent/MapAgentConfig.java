package org.example.agent;


import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.SequentialAgent;
import com.alibaba.cloud.ai.graph.agent.hook.skills.SkillsAgentHook;
import com.alibaba.cloud.ai.graph.checkpoint.savers.MemorySaver;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import com.alibaba.cloud.ai.graph.skills.registry.SkillRegistry;
import com.alibaba.cloud.ai.graph.skills.registry.classpath.ClasspathSkillRegistry;
import org.example.model.map.ChatMapResponse;
import org.example.model.map.GeoJsonProcessResponse;
import org.example.model.map.MapAgentCheckResult;
import org.redisson.api.RedissonClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;

/**
 * 地图对话系统相关智能体配置
 * 包含：信息校验智能体、响应生成智能体、工作流编排
 */
@Configuration
public class MapAgentConfig {

    @Autowired
    @Qualifier("redissonClient")
    private RedissonClient redissonClient;

    @Bean(name = "GaodeMcpAgent")
    public ReactAgent myAgent(@Qualifier("qwenChatModel") ChatModel chatModel, ToolCallbackProvider toolCallbackProvider) {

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

    /**
     * 地图信息校验智能体
     * 职责：判断用户输入是否与地图相关，无关则提示用户重新输入
     */
    @Bean(name = "mapCheckAgent")
    public ReactAgent mapCheckAgent(@Qualifier("qwenChatModel") ChatModel chatModel) {
        RedisSaver redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .build();

        return ReactAgent.builder()
                .name("map_check_agent")
                .model(chatModel)
                .outputType(MapAgentCheckResult.class)
                .outputKey("check_result")
                .instruction("你是地图信息校验专家。输入：用户自然语言查询 {input}。任务：判断用户输入是否与地图相关。地图相关查询包括：地点查询（如XX在哪里）、路线查询（如从XX到XX怎么走）、区域查询（如显示XX范围/面积）、天气查询、POI搜索、热力图、重置地图等。输出要求：- 非地图相关：返回 isMapRelated=false，suggestion给出友好提示，告诉用户可以查询什么（如地点、路线、区域、天气等）。- 地图相关：返回 isMapRelated=true，suggestion=\"信息完整\"。只返回JSON格式，不要其他解释。")
                .saver(redisSaver)
                .includeContents(true)
                .returnReasoningContents(false)
                .build();
    }

    /**
     * 地图响应生成智能体
     * 职责：将用户输入转换为标准的 ChatMapResponse 格式
     */
    @Bean(name = "mapResponseAgent")
    public ReactAgent mapResponseAgent(@Qualifier("qwenChatModel") ChatModel chatModel) {
        RedisSaver redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .build();

        return ReactAgent.builder()
                .name("map_response_agent")
                .model(chatModel)
                .outputType(ChatMapResponse.class)
                .outputKey("map_response")
                .instruction("你是地图响应生成专家。输入：用户自然语言查询 {input}。任务：根据用户输入生成标准的 ChatMapResponse 格式响应。重要要求：\n" +
                        "1. reply 字段是给用户的自然语言回复，友好清晰\n" +
                        "2. actions 数组包含0个或多个地图操作，每个操作必须包含：id（唯一ID，格式：action_时间戳_随机数）、type（动作类型）、data（动作数据）、metadata（元数据）\n" +
                        "3. 支持的动作类型：FLY_TO（飞行到位置）、MARKER（添加标记点）、POLYLINE（绘制路线）、POLYGON（绘制区域）、HEATMAP（热力图）、RESET_MAP（重置地图）\n" +
                        "4. FLY_TO 数据：center=[经度, 纬度]、zoom=缩放级别\n" +
                        "5. MARKER 数据：coordinates=[经度, 纬度]、markerType=\"icon\"、color=\"#2563eb\"、size=32，可添加 popup（title、description、imageUrl）\n" +
                        "6. POLYLINE 数据：coordinates=[[经度, 纬度], ...]、color=\"#2563eb\"、width=4\n" +
                        "7. POLYGON 数据：coordinates=[[[经度, 纬度], ...]]、fillColor=\"rgba(37, 99, 235, 0.15)\"、strokeColor=\"#2563eb\"、strokeWidth=2\n" +
                        "8. metadata 通常设置 animate=true、fitBounds=true\n" +
                        "9. requestId 可选，可以用 UUID 生成\n" +
                        "10. 只返回合法的 ChatMapResponse 格式，不要解释。")
                .saver(redisSaver)
                .includeContents(false)
                .returnReasoningContents(true)
                .build();
    }

    /**
     * 地图对话工作流
     * 编排：先执行信息校验智能体，再执行响应生成智能体
     */
    @Bean(name = "mapChatWorkflow")
    public SequentialAgent mapChatWorkflow(
            @Qualifier("mapCheckAgent") ReactAgent mapCheckAgent,
            @Qualifier("mapResponseAgent") ReactAgent mapResponseAgent) {

        return SequentialAgent.builder()
                .name("map_chat_workflow")
                .description("地图对话工作流：先校验输入是否地图相关，再生成响应")
                .subAgents(List.of(mapCheckAgent, mapResponseAgent))
                .build();
    }

    /**
     * GeoJSON 数据校验处理智能体
     * 职责：校验和处理用户上传的 GeoJSON 数据，支持伪 GeoJSON 格式转换
     */
    @Bean(name = "geoJsonProcessAgent")
    public ReactAgent geoJsonProcessAgent(@Qualifier("qwenChatModel") ChatModel chatModel) {
        RedisSaver redisSaver = RedisSaver.builder()
                .redisson(redissonClient)
                .build();

        return ReactAgent.builder()
                .name("geojson_process_agent")
                .model(chatModel)
                .outputType(GeoJsonProcessResponse.class)
                .outputKey("geojson_process_result")
                .instruction("你是 GeoJSON 数据处理专家。输入：用户上传的原始数据字符串 {input}。任务：分析并处理用户上传的地理数据。处理模式由 mode 参数决定：validate_only（仅校验）或 process（校验并处理）。重要要求：\n" +
                        "1. 首先尝试解析数据，判断是否为有效的 GeoJSON（包含 type 和 features/geometry/coordinates 字段）\n" +
                        "2. 如果是有效的标准 GeoJSON：valid=true，message=\"数据有效\"\n" +
                        "3. 如果是无效的 JSON 或非 GeoJSON 格式：valid=false，message=\"数据格式无效，原因：...\"\n" +
                        "4. 如果 mode=process 且数据有部分问题但可以修复：尝试修复并返回标准化 GeoJSON\n" +
                        "5. 伪 GeoJSON 格式包括：用引号包裹的 JSON、缺少 type 字段但有 coordinates、用 name/location 等替代标准字段的情况\n" +
                        "6. 如果数据完全没有地理意义（不是任何形式的地理数据）：valid=false，message=\"数据无地理意义，无法处理\"\n" +
                        "7. processed 字段存放处理后的标准 GeoJSON FeatureCollection（当 mode=process 且 valid=true）\n" +
                        "8. 只返回合法的 GeoJsonProcessResponse JSON 格式，不要解释。")
                .saver(redisSaver)
                .includeContents(false)
                .returnReasoningContents(true)
                .build();
    }

}
