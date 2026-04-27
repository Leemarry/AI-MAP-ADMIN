package org.example.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import redis.clients.jedis.JedisPooled;

/**
 * @auther zzyybs@126.com
 * @create 2025-07-30 14:06
 * @Description Redis 和 VectorStore 配置
 * EmbeddingModel 支持多供应商：阿里云 DashScope / OpenAI 兼容协议（火山方舟等）
 */

@Configuration
@Slf4j
public class RedisConfig
{

    // ====================== RAG 专用 Redis 配置（database 2） ======================

    @Value("${spring.rag-redis.host:localhost}")
    private String ragRedisHost;

    @Value("${spring.rag-redis.port:6379}")
    private int ragRedisPort;

    @Value("${spring.rag-redis.password:}")
    private String ragRedisPassword;

    @Value("${spring.rag-redis.database:2}")
    private int ragRedisDatabase;

    @Value("${spring.ai.dashscope.api-key:}")
    private String dashScopeApiKey;

    @Value("${rag.embedding.provider:openai}")
    private String embeddingProvider;

    @Value("${rag.embedding.openai.api-key:}")
    private String openaiApiKey;

    @Value("${rag.embedding.openai.base-url:https://ark.cn-beijing.volces.com/api/coding/v3}")
    private String openaiBaseUrl;

    @Value("${rag.embedding.openai.model:text-embedding-v3}")
    private String embeddingModelName;

    @Value("${rag.embedding.openai.dimensions:1024}")
    private int embeddingDimensions;

    @Value("${rag.redis.schema-database:2}")
    private int ragSchemaDatabase;

    /**
     * RAG 专用 JedisPooled 连接（database 2）
     */
    @Bean("ragJedisPooled")
    public JedisPooled ragJedisPooled()
    {
        JedisPooled jedisPooled;

        if (ragRedisPassword != null && !ragRedisPassword.isEmpty()) {
            String uri = String.format("redis://:%s@%s:%d/%d",
                    ragRedisPassword, ragRedisHost, ragRedisPort, ragRedisDatabase);
            jedisPooled = new JedisPooled(uri);
            log.info("RAG JedisPooled 创建成功（带密码），连接: {}:{}, database={}", ragRedisHost, ragRedisPort, ragRedisDatabase);
        } else {
            String uri = String.format("redis://%s:%d/%d", ragRedisHost, ragRedisPort, ragRedisDatabase);
            jedisPooled = new JedisPooled(uri);
            log.info("RAG JedisPooled 创建成功（无密码），连接: {}:{}, database={}", ragRedisHost, ragRedisPort, ragRedisDatabase);
        }

        return jedisPooled;
    }

    /**
     * RedisSearch 索引创建专用连接（database 0）
     * 注意：FT.CREATE 创建的索引是全局的，但只能关联 database 0 的 key
     */
    @Bean("ragSchemaJedisPooled")
    public JedisPooled ragSchemaJedisPooled()
    {
        JedisPooled jedisPooled;

        if (ragRedisPassword != null && !ragRedisPassword.isEmpty()) {
            String uri = String.format("redis://:%s@%s:%d/%d",
                    ragRedisPassword, ragRedisHost, ragRedisPort, ragSchemaDatabase);
            jedisPooled = new JedisPooled(uri);
            log.info("RAG Schema JedisPooled 创建成功（带密码），连接: {}:{}, database={}", ragRedisHost, ragRedisPort, ragSchemaDatabase);
        } else {
            String uri = String.format("redis://%s:%d/%d", ragRedisHost, ragRedisPort, ragSchemaDatabase);
            jedisPooled = new JedisPooled(uri);
            log.info("RAG Schema JedisPooled 创建成功（无密码），连接: {}:{}, database={}", ragRedisHost, ragRedisPort, ragSchemaDatabase);
        }

        return jedisPooled;
    }

    /**
     * RAG 专用 EmbeddingModel Bean（支持多供应商）
     *
     * 供应商切换方式：
     * 1. 阿里云 DashScope: rag.embedding.provider=dashscope
     * 2. OpenAI 兼容协议: rag.embedding.provider=openai （默认，支持火山方舟等）
     */
    @Bean("ragEmbeddingModel")
    @Primary
    public EmbeddingModel ragEmbeddingModel()
    {
        EmbeddingModel embeddingModel;

        if ("dashscope".equalsIgnoreCase(embeddingProvider)) {
            embeddingModel = createDashScopeEmbeddingModel();
            log.info("RAG EmbeddingModel 创建成功，供应商: DashScope, 模型: {}", embeddingModelName);
        } else {
            embeddingModel = createOpenAiCompatibleEmbeddingModel();
            log.info("RAG EmbeddingModel 创建成功，供应商: OpenAI兼容, 模型: {}, 地址: {}", embeddingModelName, openaiBaseUrl);
        }

        return embeddingModel;
    }

    /**
     * 创建阿里云 DashScope EmbeddingModel
     */
    private EmbeddingModel createDashScopeEmbeddingModel() {
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(dashScopeApiKey)
                .build();
        DashScopeEmbeddingOptions options = DashScopeEmbeddingOptions.builder()
                .model(embeddingModelName)
                .build();

        return new DashScopeEmbeddingModel(
                dashScopeApi,
                MetadataMode.EMBED,
                options
        );
    }

    /**
     * 创建 OpenAI 兼容协议的 EmbeddingModel（支持火山方舟、OpenAI 等）
     */
    private EmbeddingModel createOpenAiCompatibleEmbeddingModel() {
        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(openaiBaseUrl)
                .apiKey(openaiApiKey)
                .build();

        OpenAiEmbeddingOptions options = OpenAiEmbeddingOptions.builder()
                .model(embeddingModelName)
                .dimensions(embeddingDimensions)
                .build();

        return new OpenAiEmbeddingModel(openAiApi, MetadataMode.EMBED,options);
    }

    /**
     * RAG 专用 VectorStore Bean
     *
     * 架构说明：
     * - 数据存储在 ragRedisDatabase（默认 database 2）
     * - 索引通过 ragSchemaJedisPooled 在 database 0 创建
     *
     * RedisSearch 限制：
     * FT.CREATE 创建的索引是全局的，但只能关联 database 0 的 key
     * 因此向量数据实际上存储在 database 0，而非 database 2
     */
    @Bean("myRagVectorStore")
    public VectorStore ragVectorStore(@Qualifier("ragSchemaJedisPooled") JedisPooled ragSchemaJedisPooled,
                                      @Qualifier("ragEmbeddingModel") EmbeddingModel ragEmbeddingModel)
    {
        RedisVectorStore vectorStore = RedisVectorStore.builder(ragSchemaJedisPooled, ragEmbeddingModel)
                .indexName("rag-vector-index")
                .prefix("rag:vector:")
                .initializeSchema(true)

                // 关键：声明 source 为 TAG 类型，支持精确过滤
                .metadataFields(
                        RedisVectorStore.MetadataField.text("source") // 或 .tag("source")，推荐 tag 用于精确匹配
                )
                // 👇 改成 tag，过滤最稳定
//                .metadataFields(RedisVectorStore.MetadataField.tag("source"))
                .build();
        log.info("RAG VectorStore 创建成功，使用 Redis database {}（索引和数据均在 database 0）", ragSchemaDatabase);
        return vectorStore;
    }

    // ====================== 默认 Redis 配置（database 7） ======================

    /**
     * RedisTemplate 配置（默认 database 7）
     */
    @Bean
    @Primary
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactor)
    {
        RedisTemplate<String,Object> redisTemplate = new RedisTemplate<>();

        redisTemplate.setConnectionFactory(redisConnectionFactor);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());

        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());

        redisTemplate.afterPropertiesSet();

        return redisTemplate;
    }
}


