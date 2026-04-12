package org.example.tool;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.StringJoiner;

public class BaiduBaikeTool {

    private static final Cache<String, BaiduBaikeResponse> CACHE = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build();

    public record BaiduBaikeResponse(
            String title,
            String summary,
            String url,
            String error
    ) {}

    @Tool(description = "联网查询百度百科，用于查询：人物、历史、名词、事件、科学知识、地理、文化等百科信息", returnDirect = false)
    public String searchBaiduBaike(@ToolParam(description = "搜索关键词") String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return "关键词不能为空";
        }

        BaiduBaikeResponse cached = CACHE.getIfPresent(keyword);
        if (cached != null) {
            return formatResponse(cached);
        }

        try {
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8.toString());
            String url = "https://baike.baidu.com/item/" + encodedKeyword;

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "zh-CN,zh;q=0.9")
                    .header("Connection", "keep-alive")
                    .timeout(10000)
                    .get();

            String title = extractTitle(doc, keyword);
            String summary = extractFullContent(doc, keyword);

            BaiduBaikeResponse resp = new BaiduBaikeResponse(title, summary, url, null);
            CACHE.put(keyword, resp);
            return formatResponse(resp);

        } catch (IOException e) {
            return "百度百科访问失败，请检查网络连接或稍后重试。错误：" + e.getMessage();
        } catch (Exception e) {
            return "百度百科查询失败：" + e.getMessage();
        }
    }

    private String extractTitle(Document doc, String keyword) {
        Element titleEl = doc.selectFirst("h1");
        if (titleEl != null) {
            String text = titleEl.text().trim();
            if (!text.isEmpty() && text.length() < 50) {
                return text;
            }
        }
        return keyword;
    }

    private String extractFullContent(Document doc, String keyword) {
        StringBuilder content = new StringBuilder();

        Elements paras = doc.select("p");
        int count = 0;
        int maxParas = 20;

        for (Element p : paras) {
            if (count >= maxParas) break;

            String text = p.text().trim();
            if (text.length() > 20 && !isGarbageText(text)) {
                content.append(text).append("\n\n");
                count++;
            }
        }

        if (content.length() < 50) {
            Element div = doc.selectFirst("#bodyWrapper");
            if (div != null) {
                String text = div.text().trim();
                if (text.length() > 100) {
                    content = new StringBuilder(text);
                }
            }
        }

        if (content.length() < 50) {
            String bodyText = doc.body().text();
            int idx = bodyText.indexOf(keyword);
            if (idx >= 0) {
                int start = Math.max(0, idx - 20);
                int end = Math.min(bodyText.length(), start + 2000);
                content = new StringBuilder(bodyText.substring(start, end));
            }
        }

        String result = content.toString().trim();
        if (result.length() > 2000) {
            result = result.substring(0, 2000) + "...";
        }

        return result.isEmpty() ? "未找到百科内容" : result;
    }

    private boolean isGarbageText(String text) {
        if (text == null || text.isEmpty()) return true;
        if (text.length() < 20) return true;
        String lower = text.toLowerCase();
        return lower.contains("使用百度前必读") || lower.contains("百科协议") ||
               lower.contains("隐私政策") || lower.contains("京icp证") ||
               lower.contains("copyright") || lower.contains("百度百科合作平台") ||
               lower.contains("登录") || lower.contains("注册") ||
               (lower.contains("首页") && text.length() < 50);
    }

    private String formatResponse(BaiduBaikeResponse resp) {
        StringBuilder sb = new StringBuilder();
        sb.append("【").append(resp.title()).append("】\n\n");
        sb.append(resp.summary()).append("\n\n");
        sb.append("来源：").append(resp.url());
        return sb.toString();
    }
}