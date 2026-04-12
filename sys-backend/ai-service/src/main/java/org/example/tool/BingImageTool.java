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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class BingImageTool {

    private static final Cache<String, BingImageResponse> CACHE = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build();

    public record BingImageResponse(
            String keyword,
            List<String> imageUrls,
            String error
    ) {}

    @Tool(description = "联网搜索必应图片，用于查找图片链接。支持搜索人物、风景、物品、动漫、标志等各类图片。返回多个图片URL。", returnDirect = false)
    public String searchBingImage(@ToolParam(description = "搜索关键词") String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return "关键词不能为空";
        }

        BingImageResponse cached = CACHE.getIfPresent(keyword);
        if (cached != null) {
            return formatResponse(cached);
        }

        try {
            String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8.toString());
            String url = "https://cn.bing.com/images/search?q=" + encodedKeyword + "&form=HDRSC2&first=0";

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .header("Accept-Language", "zh-CN,zh;q=0.9")
                    .header("Connection", "keep-alive")
                    .timeout(10000)
                    .get();

            List<String> imageUrls = extractImageUrls(doc);

            BingImageResponse resp = new BingImageResponse(keyword, imageUrls, null);
            CACHE.put(keyword, resp);
            return formatResponse(resp);

        } catch (IOException e) {
            BingImageResponse resp = new BingImageResponse(keyword, null, "图片搜索失败：" + e.getMessage());
            CACHE.put(keyword, resp);
            return "必应图片搜索失败，请检查网络连接或稍后重试。错误：" + e.getMessage();
        } catch (Exception e) {
            BingImageResponse resp = new BingImageResponse(keyword, null, "图片搜索失败：" + e.getMessage());
            CACHE.put(keyword, resp);
            return "必应图片搜索失败：" + e.getMessage();
        }
    }

    private List<String> extractImageUrls(Document doc) {
        List<String> urls = new ArrayList<>();

        Elements images = doc.select("img");
        for (Element img : images) {
            String src = img.attr("src");
            String dataSrc = img.attr("data-src");
            String href = img.attr("href");

            if (!src.isEmpty() && isImageUrl(src) && !isIconOrLogo(src)) {
                urls.add(src);
            }
            if (!dataSrc.isEmpty() && isImageUrl(dataSrc) && !urls.contains(dataSrc)) {
                urls.add(dataSrc);
            }
            if (!href.isEmpty() && href.contains("?id=") && !urls.contains(href)) {
                urls.add(href);
            }

            if (urls.size() >= 10) break;
        }

        Elements links = doc.select("a.iusc");
        for (Element link : links) {
            String m = link.attr("m");
            if (!m.isEmpty()) {
                int idx = m.indexOf("\"murl\":\"");
                if (idx > 0) {
                    int start = idx + 8;
                    int end = m.indexOf("\"", start);
                    if (end > start) {
                        String imgUrl = m.substring(start, end);
                        imgUrl = imgUrl.replace("\\/", "/");
                        if (!urls.contains(imgUrl)) {
                            urls.add(imgUrl);
                        }
                    }
                }
            }
            if (urls.size() >= 10) break;
        }

        Elements thumbs = doc.select("div.imgpt a");
        for (Element thumb : thumbs) {
            String href = thumb.attr("href");
            if (!href.isEmpty() && href.contains("梅花7d76")) {
                String imgUrl = "https://cn.bing.com" + href;
                if (!urls.contains(imgUrl)) {
                    urls.add(imgUrl);
                }
            }
            if (urls.size() >= 10) break;
        }

        return urls;
    }

    private boolean isImageUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        if (url.startsWith("/sa/") || url.startsWith("data:")) return false;
        String lower = url.toLowerCase();
        return (lower.contains(".jpg") || lower.contains(".jpeg") ||
                lower.contains(".png") || lower.contains(".gif") ||
                lower.contains(".webp") || lower.contains(".bmp") ||
                lower.contains("/th?id=") || lower.contains("sinakd") ||
                lower.contains("photocdn") || lower.contains("nbd") ||
                lower.contains("dtstatic")) &&
                !lower.contains("icon") && !lower.contains("logo") &&
                !lower.contains("favicon") && !lower.contains("feedback");
    }

    private boolean isIconOrLogo(String url) {
        if (url == null || url.isEmpty()) return true;
        String lower = url.toLowerCase();
        return lower.contains("icon") || lower.contains("logo") ||
               lower.contains("favicon") || lower.contains("toolbar");
    }

    private String formatResponse(BingImageResponse resp) {
        if (resp.error() != null) {
            return resp.error();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("【必应图片搜索: ").append(resp.keyword()).append("】\n\n");

        List<String> urls = resp.imageUrls();
        if (urls == null || urls.isEmpty()) {
            sb.append("未找到相关图片");
        } else {
            sb.append("找到 ").append(urls.size()).append(" 张图片：\n\n");
            for (int i = 0; i < urls.size(); i++) {
                sb.append(i + 1).append(". ").append(urls.get(i)).append("\n");
            }
        }

        return sb.toString();
    }
}