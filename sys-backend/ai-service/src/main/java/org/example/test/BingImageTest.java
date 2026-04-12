package org.example.test;

import com.github.benmanes.caffeine.cache.Cache;
import org.example.tool.BingImageTool;

import java.lang.reflect.Field;

public class BingImageTest {

    public static void main(String[] args) throws Exception {
        clearCache();

        BingImageTool tool = new BingImageTool();

        System.out.println("========== 必应图片搜索测试 ==========");
        System.out.println("测试关键词：刘德华\n");

        String result = tool.searchBingImage("刘德华");

        System.out.println("========== 搜索结果 ==========");
        System.out.println(result);
    }

    private static void clearCache() throws Exception {
        Field field = BingImageTool.class.getDeclaredField("CACHE");
        field.setAccessible(true);
        Cache<?, ?> cache = (Cache<?, ?>) field.get(null);
        if (cache != null) {
            cache.invalidateAll();
            System.out.println("缓存已清除\n");
        }
    }
}