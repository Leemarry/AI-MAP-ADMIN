package org.example.config;

import cn.hutool.crypto.SecureUtil;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @auther zzyybs@126.com
 * @create 2025-07-30 12:16
 * @Description 向量数据库初始化配置
 * 支持：
 * - 100MB+ 大文件流式读取
 * - 文件未变更 → 跳过
 * - 文件已变更 → 自动删除旧向量 → 写入新向量
 */
@Configuration
@Slf4j
public class InitVectorDatabaseConfig
{
    private static final String DOC_SOURCE = "default-knowledge-base";

    @Autowired
    @Qualifier("myRagVectorStore")
    private VectorStore vectorStore;

    @Autowired
    @Qualifier("ragJedisPooled")
    private JedisPooled ragJedisPooled;

    @Autowired
    @Qualifier("ragSchemaJedisPooled")
    private  JedisPooled ragSchemaJedisPooled;

    @Value("${rag.init.file:classpath:ops.md}")
    private Resource opsFile;

    @Value("${rag.init.enabled:true}")
    private boolean initEnabled;

    @Value("${rag.init.chunk-size:1000}")
    private int chunkSize;

    @Value("${rag.init.chunk-overlap:200}")
    private int chunkOverlap;

    @PostConstruct
    public void init()
    {
        if (!initEnabled) {
            log.info("RAG 向量库初始化已禁用，跳过");
            return;
        }

        log.info("开始初始化 RAG 向量库...");

        try {
            // 1. 计算文件 Hash（流式读取，不占用大量内存）
            String fileHash = computeFileHash(opsFile);
            log.info("文件 Hash: {}", fileHash);

            // 2. 检查文件是否发生变更
            String lastHashKey = "rag:file-hash:" + DOC_SOURCE;
            String lastHash = ragJedisPooled.get(lastHashKey);

            if (fileHash.equals(lastHash)) {
                log.info("文件未发生变更，跳过向量库初始化（Hash: {}）", fileHash);
                return;
            }

            log.info("文件已发生变更，开始处理... (旧Hash: {}, 新Hash: {})", lastHash, fileHash);

            // 3. 删除旧向量数据
            deleteOldVectors();

            // 4. 流式读取文件并分块写入向量库
            loadAndIndexFile();

            // 5. 更新文件 Hash
            ragJedisPooled.set(lastHashKey, fileHash);
            log.info("向量库初始化完成，文件 Hash 已更新");

        } catch (Exception e) {
            log.error("向量库初始化失败: {}", e.getMessage(), e);
            throw new RuntimeException("向量库初始化失败", e);
        }
    }

    /**
     * 计算文件 Hash（支持大文件，流式读取）
     */
    private String computeFileHash(Resource resource) {
        try (InputStream inputStream = resource.getInputStream()) {
            return SecureUtil.md5(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("计算文件 Hash 失败", e);
        }
    }

    /**
     * 删除旧向量数据（基于 FilterExpression）
     * 官方做法：使用 FilterExpressionBuilder 构建过滤条件
     */
    private void deleteOldVectors() {
        log.info("开始删除旧向量数据，来源: {}", DOC_SOURCE);

        try {
            FilterExpressionBuilder b = new FilterExpressionBuilder();
            var exp = b.eq("source", DOC_SOURCE).build();
            vectorStore.delete(exp);
            log.info("旧向量数据删除完成");

            // TODO: 删除旧向量数据 ragSchemaJedisPooled
            String keyPrefix = "rag:vector:";
            String matchPattern = keyPrefix + "*";

            List<String> allKeys = new ArrayList<>();
            String cursor = ScanParams.SCAN_POINTER_START;
            ScanParams scanParams = new ScanParams().match(matchPattern).count(1000);

            // 遍历获取所有匹配的 Key
            do {
                ScanResult<String> ret = ragSchemaJedisPooled.scan(cursor, scanParams);
                allKeys.addAll(ret.getResult());
                cursor = ret.getCursor();
            } while (!cursor.equals(ScanParams.SCAN_POINTER_START));

            // 批量删除
            if (!allKeys.isEmpty()) {
                long deletedCount = ragSchemaJedisPooled.del(allKeys.toArray(new String[0]));
                log.info("✅ 已删除 {} 条向量数据", deletedCount);
            } else {
                log.info("ℹ️ 未找到匹配的向量数据，无需删除");
            }

        } catch (Exception e) {
            log.warn("删除旧向量数据失败（可能为空）: {}", e.getMessage());
        }
    }

    /**
     * 流式加载文件并写入向量库
     */
    private void loadAndIndexFile() {
        log.info("开始读取文件并分块...");

        // 1. 读取文件
        TextReader textReader = new TextReader(opsFile);
        textReader.setCharset(Charset.defaultCharset());

        // 2. 添加源标记元数据（用于后续删除过滤）
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("source", DOC_SOURCE);
        textReader = new TextReader(opsFile);
        textReader.setCharset(Charset.defaultCharset());

        // 3. 分块处理
        TokenTextSplitter splitter = new TokenTextSplitter(chunkSize, chunkOverlap, 5, 10000, true);
        List<Document> chunks = splitter.transform(textReader.read());
        log.info("文件分块完成，共 {} 个文档块", chunks.size());

        // 4. 为每个 chunk 添加源标记
        for (Document chunk : chunks) {
            chunk.getMetadata().put("source", DOC_SOURCE);
        }

        // 5. 写入向量库
        vectorStore.add(chunks);
        log.info("向量数据写入完成，共 {} 个文档块", chunks.size());
    }

}
