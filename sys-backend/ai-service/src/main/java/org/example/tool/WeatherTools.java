package org.example.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.Random;

public class WeatherTools {

    private static final Random random = new Random();

    @Tool(description = "获取天气信息", returnDirect = true)
    public String getWeather(@ToolParam(description = "城市名称") String city) {
        System.out.println("getWeather() called with city: " + city);
        String[] weathers = {"晴朗", "多云", "阴天", "小雨", "大雨", "雷阵雨", "雪"};
        String weather = weathers[random.nextInt(weathers.length)];
        int temp = -10 + random.nextInt(45);
        int humidity = 30 + random.nextInt(60);
        return String.format("城市：%s，天气：%s，温度：%d°C，湿度：%d%%", city, weather, temp, humidity);
    }
}
