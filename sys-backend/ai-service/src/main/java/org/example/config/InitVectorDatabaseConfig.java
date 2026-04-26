package org.example.config;

import cn.hutool.crypto.SecureUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import redis.clients.jedis.JedisPooled;

import java.nio.charset.Charset;
import java.util.List;

/**
 * @auther zzyybs@126.com
 * @create 2025-07-30 12:16
 * @Description 向量数据库初始化配置
 * 应用启动时自动读取文件并写入向量库，支持去重
 */
@Configuration
@Slf4j
public class InitVectorDatabaseConfig
{
    @Autowired
    @Qualifier("ragVectorStore")
    private VectorStore vectorStore;

    @Autowired
    @Qualifier("ragJedisPooled")
    private JedisPooled ragJedisPooled;

    @Value("${rag.init.file:classpath:ops.txt}")
    private Resource opsFile;

    @Value("${rag.init.enabled:true}")
    private boolean initEnabled;

    @PostConstruct
    public void init()
    {
        if (!initEnabled) {
            log.info("RAG 向量库初始化已禁用，跳过");
            return;
        }

        log.info("开始初始化 RAG 向量库...");

        try {
            // 1. 读取文件
            TextReader textReader = new TextReader(opsFile);
            textReader.setCharset(Charset.defaultCharset());

            // 2. 文件转换为向量(开启分词)
            List<Document> list = new TokenTextSplitter().transform(textReader.read());
            log.info("文件读取完成，分割为 {} 个文档块", list.size());

            // 3. 去重逻辑：使用 Redis SETNX 防止重复初始化
            String sourceMetadata = (String)textReader.getCustomMetadata().get("source");
            String textHash = SecureUtil.md5(sourceMetadata);
            String redisKey = "vector-init-check:" + textHash;

            // 使用 JedisPooled 的 SETNX 进行去重（key不存在时才设置）
            Long retFlag = ragJedisPooled.setnx(redisKey, "1");

            if(retFlag == 1) {
                // 设置30天过期
                ragJedisPooled.expire(redisKey, 86400 * 30);
                // 首次初始化，写入向量数据库
                vectorStore.add(list);
                log.info("向量数据初始化成功，共 {} 个文档块", list.size());
            } else {
                log.info("向量初始化数据已经加载过，跳过重复操作");
            }
        } catch (Exception e) {
            log.error("向量库初始化失败: {}", e.getMessage(), e);
            throw new RuntimeException("向量库初始化失败", e);
        }
    }

}
