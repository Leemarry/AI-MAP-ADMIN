package org.example.config;



import com.alibaba.cloud.ai.graph.RunnableConfig;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.checkpoint.BaseCheckpointSaver;
import com.alibaba.cloud.ai.graph.checkpoint.Checkpoint;
import com.alibaba.cloud.ai.graph.checkpoint.savers.redis.RedisSaver;
import com.alibaba.cloud.ai.graph.serializer.StateSerializer;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;

import java.io.*;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedList;
import java.util.Optional;

/**
 * 优化版的 RedisSaver，只保留最新的几个 Checkpoint，避免重复存储
 *
 * 设计原理：
 * 1. ReactAgent 在对话过程中会多次保存 Checkpoint
 * 2. 每个 Checkpoint 都包含完整的消息历史（累加的，不是增量的）
 * 3. 保留最新 2 个 Checkpoint 足以恢复会话上下文
 * 4. 超过限制时，清理旧的 Checkpoint，只保留最新的
 */
@Slf4j
public class OptimizedRedisSaver implements BaseCheckpointSaver {

    private final RedisSaver delegate;
    private final RedissonClient redissonClient;
    private final StateSerializer stateSerializer;
    private final int maxCheckpoints;

    private static final String CHECKPOINT_PREFIX = "graph:checkpoint:content:";
    private static final String THREAD_META_PREFIX = "graph:thread:meta:";
    private static final String FIELD_THREAD_ID = "thread_id";

    public OptimizedRedisSaver(RedisSaver delegate, RedissonClient redissonClient, StateSerializer stateSerializer, int maxCheckpoints) {
        this.delegate = delegate;
        this.redissonClient = redissonClient;
        this.stateSerializer = stateSerializer;
        this.maxCheckpoints = maxCheckpoints;
    }

    public OptimizedRedisSaver(RedisSaver delegate, RedissonClient redissonClient, StateSerializer stateSerializer) {
        this(delegate, redissonClient, stateSerializer, 2);
    }

    @Override
    public Collection<Checkpoint> list(RunnableConfig config) {
        return delegate.list(config);
    }

    @Override
    public Optional<Checkpoint> get(RunnableConfig config) {
        return delegate.get(config);
    }

    @Override
    public RunnableConfig put(RunnableConfig config, Checkpoint checkpoint) throws Exception {
        String threadId = config.threadId().orElse("$default");

        if (threadId.equals("$default")) {
            return delegate.put(config, checkpoint);
        }

        try {
            RunnableConfig result = delegate.put(config, checkpoint);

            Collection<Checkpoint> checkpoints = delegate.list(config);
            if (checkpoints.size() > maxCheckpoints) {
                trimOldCheckpoints(threadId, checkpoints);
            }

            log.debug("Checkpoint 保存完成, threadId: {}, 当前数量: {}", threadId, checkpoints.size());
            return result;

        } catch (Exception e) {
            log.error("保存 Checkpoint 失败, threadId: {}", threadId, e);
            throw e;
        }
    }

    private void trimOldCheckpoints(String threadName, Collection<Checkpoint> allCheckpoints) {
        try {
            LinkedList<Checkpoint> checkpointList = new LinkedList<>(allCheckpoints);

            while (checkpointList.size() > maxCheckpoints) {
                checkpointList.removeLast();
            }

            String actualThreadId = getActualThreadId(threadName);
            if (actualThreadId == null) {
                log.warn("无法获取 threadId 对应的实际 ID: {}", threadName);
                return;
            }

            String serialized = serializeCheckpointsWithCustomSerializer(checkpointList);
            RBucket<String> bucket = redissonClient.getBucket(CHECKPOINT_PREFIX + actualThreadId);
            bucket.set(serialized);

            log.info("已清理旧 Checkpoint, threadId: {}, 保留数量: {}", threadName, checkpointList.size());

        } catch (Exception e) {
            log.error("清理旧 Checkpoint 失败, threadId: {}", threadName, e);
        }
    }

    private String getActualThreadId(String threadName) {
        try {
            RMap<String, String> meta = redissonClient.getMap(THREAD_META_PREFIX + threadName);
            return meta.get(FIELD_THREAD_ID);
        } catch (Exception e) {
            log.error("获取实际 threadId 失败: {}", threadName, e);
            return null;
        }
    }

    private String serializeCheckpointsWithCustomSerializer(LinkedList<Checkpoint> checkpoints) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeInt(checkpoints.size());
            for (Checkpoint checkpoint : checkpoints) {
                writeCheckpointWithCustomSerializer(checkpoint, oos);
            }
            oos.flush();
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        }
    }

    private void writeCheckpointWithCustomSerializer(Checkpoint checkpoint, ObjectOutput out) throws IOException {
        out.writeUTF(checkpoint.getId());
        writeNullableUTF(checkpoint.getNodeId(), out);
        writeNullableUTF(checkpoint.getNextNodeId(), out);

        com.alibaba.cloud.ai.graph.OverAllState state = (com.alibaba.cloud.ai.graph.OverAllState)
                stateSerializer.stateFactory().apply(checkpoint.getState());
        stateSerializer.write(state, out);
    }

    private void writeNullableUTF(String value, ObjectOutput out) throws IOException {
        out.writeBoolean(value != null);
        if (value != null) {
            out.writeUTF(value);
        }
    }

    @Override
    public Tag release(RunnableConfig config) throws Exception {
        return delegate.release(config);
    }
}
