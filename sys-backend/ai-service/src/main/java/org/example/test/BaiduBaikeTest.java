package org.example.test;

import com.github.benmanes.caffeine.cache.Cache;
import org.example.tool.BaiduBaikeTool;

import java.lang.reflect.Field;

public class BaiduBaikeTest {

    public static void main(String[] args) throws Exception {
        clearCache();

        BaiduBaikeTool tool = new BaiduBaikeTool();

        System.out.println("========== 百度百科测试 ==========");
        System.out.println("测试关键词：苏轼\n");

        String result = tool.searchBaiduBaike("苏轼");

        System.out.println("========== 查询结果 ==========");
        System.out.println(result);
    }

    private static void clearCache() throws Exception {
        Field field = BaiduBaikeTool.class.getDeclaredField("CACHE");
        field.setAccessible(true);
        Cache<?, ?> cache = (Cache<?, ?>) field.get(null);
        if (cache != null) {
            cache.invalidateAll();
            System.out.println("缓存已清除\n");
        }
    }
}