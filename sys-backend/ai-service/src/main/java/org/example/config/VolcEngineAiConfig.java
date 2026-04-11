package org.example.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.AsyncMcpToolCallbackProvider;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class VolcEngineAiConfig {

    // 公共聊天参数
    @Value("${volcengine.chat.temperature:0.7}")
    private Double temperature;

    @Value("${volcengine.chat.max-tokens:2048}")
    private Integer maxTokens;

    // ==================== 模型1：豆包 Doubao ====================
    @Value("${volcengine.model1.base-url}")
    private String doubaoBaseUrl;

    @Value("${volcengine.model1.api-key}")
    private String doubaoApiKey;

    @Value("${volcengine.model1.model-name}")
    private String doubaoModelName;

    @Value("${volcengine.model1.completions-path}")
    private String doubaoCompletionsPath;

    // ==================== 模型2：Kimi ====================
    @Value("${volcengine.model2.base-url}")
    private String kimiBaseUrl;

    @Value("${volcengine.model2.api-key}")
    private String kimiApiKey;

    @Value("${volcengine.model2.model-name}")
    private String kimiModelName;

    @Value("${volcengine.model2.completions-path}")
    private String kimiCompletionsPath;

    // ======================================================
    // ChatModel Bean：使用 模型名 作为 Bean 名称
    // ======================================================

    /**
     * 豆包模型 Bean
     */
    @Bean("doubaoChatModel")
    @Primary  // 默认 Bean
    public ChatModel doubaoChatModel() {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(doubaoBaseUrl)
                .apiKey(doubaoApiKey)
                .completionsPath(doubaoCompletionsPath)
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(doubaoModelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(options)
                .build();
    }


    /**
     * 豆包模型 Bean + MCP
     */
    @Bean("doubaoChatModelWithMcp")
    @Primary  // 默认 Bean
    public ChatModel doubaoChatModelWhithMcp(ToolCallbackProvider toolCallbackProvider) {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(doubaoBaseUrl)
                .apiKey(doubaoApiKey)
                .completionsPath(doubaoCompletionsPath)
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(doubaoModelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .toolCallbacks(toolCallbackProvider.getToolCallbacks())
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(options)

                .build();
    }

    /**
     * Kimi 模型 Bean
     */
    @Bean("kimiChatModel")
    public ChatModel kimiChatModel() {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(kimiBaseUrl)
                .apiKey(kimiApiKey)
                .completionsPath(kimiCompletionsPath)
                .build();

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(kimiModelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .build();

        return OpenAiChatModel.builder()
                .openAiApi(openAiApi)
                .defaultOptions(options)
                .build();
    }



    // ======================================================
    // ChatClient Bean：使用 @Qualifier 指定 Bean
    // ======================================================

    @Bean("doubaoChatClient")
    public ChatClient doubaoChatClient(@Qualifier("doubaoChatModel") ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .build();
    }

    // 注入：ChatModel + MCP 工具回调  , ToolCallbackProvider   SyncMcpToolCallbackProvider
    @Bean("doubaoChatClientMcp")
    public ChatClient doubaoChatClient2(@Qualifier("doubaoChatModel") ChatModel chatModel, ToolCallbackProvider tools) {
        return ChatClient.builder(chatModel)
                .defaultToolCallbacks(tools.getToolCallbacks()) // 添加MCP协议 工具
                .build();
    }

    @Bean("kimiChatClient")
    public ChatClient kimiChatClient(@Qualifier("kimiChatModel") ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }




    private final String QWEN_MODEL = "qwen-max";

    /**
     * 方式1:${}
     * 持有yml文件配置：spring.ai.dashscope.api-key=${aliQwen-api}
     */
    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;


    @Bean(name = "qwenChatModel")
    public ChatModel qwen() {
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(apiKey)
                .build();
        return DashScopeChatModel.builder()
                .dashScopeApi(dashScopeApi)
                .defaultOptions(DashScopeChatOptions.builder().withModel(QWEN_MODEL).build())
                .build();
    }


    @Bean(name = "qwenChatClient")
    public ChatClient qwenChatClient(@Qualifier("qwenChatModel") ChatModel qwen) {
        return ChatClient.builder(qwen)
                .build();
    }

}