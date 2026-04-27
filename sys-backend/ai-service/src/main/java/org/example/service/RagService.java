package org.example.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG 业务服务示例
 * 演示如何在业务代码中使用 VectorStore 进行检索增强生成
 */
@Service
@Slf4j
public class RagService
{
    @Autowired
    @Qualifier("myRagVectorStore")
    private VectorStore vectorStore;

    @Autowired
    @Qualifier("doubaoChatModel")
    private ChatModel chatModel;

    /**
     * 基于 RAG 的智能问答
     *
     * @param question 用户问题
     * @return AI 生成的答案
     */
    public String answerQuestion(String question)
    {
        // Step 1: 从向量库检索相关文档
        List<Document> relevantDocs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .build()
        );
        log.info("检索到 {} 个相关文档", relevantDocs.size());

        if (relevantDocs.isEmpty()) {
            return "抱歉，知识库中没有找到相关信息。";
        }

        // Step 2: 合并文档内容作为上下文
        String context = relevantDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // Step 3: 使用 ChatClient 生成答案
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        String answer = chatClient.prompt()
                .system("你是一个专业的助手。请基于以下上下文回答用户的问题。如果上下文中没有相关信息，请如实告知用户。")
                .user("上下文：\n" + context + "\n\n问题：" + question)
                .call()
                .content();

        log.info("RAG 问答完成，问题: {}, 答案长度: {}", question, answer.length());
        return answer;
    }

    /**
     * 添加文档到向量库
     *
     * @param content    文档内容
     * @param metadata   文档元数据（可选）
     */
    public void addDocument(String content, java.util.Map<String, Object> metadata)
    {
        Document doc = new Document(content, metadata);
        vectorStore.add(List.of(doc));
        log.info("文档已添加到向量库，内容长度: {}", content.length());
    }

    /**
     * 批量添加文档到向量库
     *
     * @param contents 文档内容列表
     */
    public void addDocuments(List<String> contents)
    {
        List<Document> docs = contents.stream()
                .map(content -> new Document(content))
                .collect(Collectors.toList());
        vectorStore.add(docs);
        log.info("批量添加了 {} 个文档到向量库", docs.size());
    }

    /**
     * 搜索相似文档（不生成答案，仅返回相关文档）
     *
     * @param query  查询文本
     * @param topK   返回最相关的 K 个文档
     * @return 相关文档列表
     */
    public List<Document> searchDocuments(String query, int topK)
    {
        return vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .build()
        );
    }

    /**
     * 基于 RAG 的简单问答（非流式，适合 GET 请求测试）
     *
     * @param question 用户问题
     * @return AI 生成的答案
     */
    public String askQuestion(String question)
    {
        // Step 1: 从向量库检索相关文档
        List<Document> relevantDocs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .build()
        );
        log.info("检索到 {} 个相关文档", relevantDocs.size());

        if (relevantDocs.isEmpty()) {
            return "抱歉，知识库中没有找到相关信息。";
        }

        // Step 2: 合并文档内容作为上下文
        String context = relevantDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // Step 3: 使用 ChatClient 生成答案
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        String answer = chatClient.prompt()
                .system("你是一个专业的助手。请基于以下上下文回答用户的问题。如果上下文中没有相关信息，请如实告知用户。")
                .user("上下文：\n" + context + "\n\n问题：" + question)
                .call()
                .content();

        log.info("RAG 问答完成，问题: {}, 答案长度: {}", question, answer.length());
        return answer;
    }

    /**
     * 基于 RAG 的流式问答（适合 SSE 推送）
     *
     * @param question 用户问题
     * @return 流式输出内容
     */
    public Flux<String> streamAskQuestion(String question)
    {
        // Step 1: 从向量库检索相关文档
        List<Document> relevantDocs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(5)
                        .build()
        );
        log.info("检索到 {} 个相关文档", relevantDocs.size());

        if (relevantDocs.isEmpty()) {
            return Flux.just("抱歉，知识库中没有找到相关信息。");
        }

        // Step 2: 合并文档内容作为上下文
        String context = relevantDocs.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        // Step 3: 使用 ChatClient 流式生成答案
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        return chatClient.prompt()
                .system("你是一个专业的助手。请基于以下上下文回答用户的问题。如果上下文中没有相关信息，请如实告知用户。")
                .user("上下文：\n" + context + "\n\n问题：" + question)
                .stream()
                .content()
                .doOnComplete(() -> log.info("RAG 流式问答完成，问题: {}", question))
                .doOnError(e -> log.error("RAG 流式问答失败: {}", e.getMessage()));
    }
}
