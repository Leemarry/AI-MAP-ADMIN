


package org.example.tool;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class BingImageTool {

    private static final Cache<String, BingImageResponse> CACHE = Caffeine.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build();

    private static final ExecutorService VALIDATION_EXECUTOR = Executors.newFixedThreadPool(5);

    private static final ObjectMapper JSON_MAPPER = new ObjectMapper();

    public record BingImageResponse(
            String keyword,
            List<ImageInfo> images,
            String error
    ) {}

    public record ImageInfo(
            String url,
            String title,
            String source
    ) {}

    @Tool(description = "联网搜索必应图片，用于查找图片链接。支持搜索人物、风景、物品、动漫、标志等各类图片。返回已验证可访问的高清图片链接。", returnDirect = false)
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

            List<String> rawUrls = extractHighResImageUrls(doc);

            if (rawUrls.isEmpty()) {
                return "未找到相关图片，请尝试其他关键词";
            }

            List<ImageInfo> validatedImages = validateImageUrls(rawUrls);

            BingImageResponse resp = new BingImageResponse(keyword, validatedImages, null);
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

    private List<String> extractHighResImageUrls(Document doc) {
        Set<String> urls = new LinkedHashSet<>();

        Elements iuscLinks = doc.select("a.iusc");
        for (Element link : iuscLinks) {
            String mAttr = link.attr("m");
            if (!mAttr.isEmpty()) {
                try {
                    String imgUrl = extractMurlFromJson(mAttr);
                    if (imgUrl != null && !imgUrl.isEmpty()) {
                        urls.add(imgUrl);
                    }
                } catch (Exception ignored) {
                    // 解析失败，尝试其他方法
                }
            }
            if (urls.size() >= 20) break;
        }

        if (urls.isEmpty()) {
            Elements images = doc.select("img");
            for (Element img : images) {
                String src = img.attr("src");
                String dataSrc = img.attr("data-src");

                String highResUrl = extractBestImageUrl(src, dataSrc);
                if (highResUrl != null && !highResUrl.isEmpty()) {
                    urls.add(highResUrl);
                }
                if (urls.size() >= 20) break;
            }
        }

        return new ArrayList<>(urls);
    }

    private String extractMurlFromJson(String mAttr) {
        try {
            JsonNode node = JSON_MAPPER.readTree(mAttr);
            String murl = node.path("murl").asText(null);
            if (murl != null && !murl.isEmpty() && isValidImageUrl(murl)) {
                return murl;
            }

            String turl = node.path("turl").asText(null);
            if (turl != null && !turl.isEmpty() && isValidImageUrl(turl)) {
                return turl;
            }
        } catch (Exception ignored) {
            // 尝试字符串解析
            int idx = mAttr.indexOf("\"murl\":\"");
            if (idx > 0) {
                int start = idx + 8;
                int end = mAttr.indexOf("\"", start);
                if (end > start) {
                    String imgUrl = mAttr.substring(start, end);
                    imgUrl = imgUrl.replace("\\/", "/");
                    if (isValidImageUrl(imgUrl)) {
                        return imgUrl;
                    }
                }
            }
        }
        return null;
    }

    private String extractBestImageUrl(String src, String dataSrc) {
        String primary = dataSrc != null && !dataSrc.isEmpty() ? dataSrc : src;
        if (primary != null && !primary.isEmpty() && isValidImageUrl(primary)) {
            return primary;
        }
        return null;
    }

    private boolean isValidImageUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        if (url.startsWith("/sa/") || url.startsWith("data:")) return false;

        String lower = url.toLowerCase();
        boolean hasImageExtension = lower.contains(".jpg") || lower.contains(".jpeg") ||
                lower.contains(".png") || lower.contains(".webp") ||
                lower.contains(".gif") || lower.contains("/th?id=") ||
                lower.contains("photocdn") || lower.contains("nbd");

        boolean notIconOrLogo = !lower.contains("icon") && !lower.contains("logo") &&
                !lower.contains("favicon") && !lower.contains("feedback") &&
                !lower.contains("toolbar");

        return hasImageExtension && notIconOrLogo;
    }

    private List<ImageInfo> validateImageUrls(List<String> urls) {
        List<CompletableFuture<ImageInfo>> futures = urls.stream()
                .limit(15)
                .map(url -> CompletableFuture.supplyAsync(() -> {
                    if (isImageAccessible(url)) {
                        return new ImageInfo(url, null, null);
                    }
                    return null;
                }, VALIDATION_EXECUTOR))
                .toList();

        return futures.stream()
                .map(CompletableFuture::join)
                .filter(info -> info != null)
                .limit(10)
                .collect(Collectors.toList());
    }

    private boolean isImageAccessible(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("HEAD");
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(3000);
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            int responseCode = connection.getResponseCode();
            connection.disconnect();

            if (responseCode == 200) {
                String contentType = connection.getContentType();
                return contentType != null && contentType.toLowerCase().startsWith("image/");
            }

            return (responseCode >= 200 && responseCode < 400);
        } catch (Exception e) {
            return false;
        }
    }

    private String formatResponse(BingImageResponse resp) {
        if (resp.error() != null) {
            return resp.error();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("【必应图片搜索: ").append(resp.keyword()).append("】\n\n");

        List<ImageInfo> images = resp.images();
        if (images == null || images.isEmpty()) {
            sb.append("未找到相关图片，所有链接均无法访问");
        } else {
            sb.append("找到 ").append(images.size()).append(" 张可访问的图片：\n\n");
            for (int i = 0; i < images.size(); i++) {
                ImageInfo img = images.get(i);
                sb.append(i + 1).append(". ").append(img.url()).append("\n");
            }
        }

        return sb.toString();
    }
}