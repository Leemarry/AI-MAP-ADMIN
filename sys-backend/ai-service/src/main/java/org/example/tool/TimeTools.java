package org.example.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class TimeTools {

    private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    @Tool(description = "获取当前时间，可指定时区和格式", returnDirect = false)
    public String getCurrentTime(
            @ToolParam(description = "时区，如 Asia/Shanghai、America/New_York，默认为 Asia/Shanghai") String timezone,
            @ToolParam(description = "格式：datetime-日期时间，date-仅日期，time-仅时间，默认为 datetime") String format) {
        if (timezone == null || timezone.isBlank()) {
            timezone = "Asia/Shanghai";
        }
        if (format == null || format.isBlank()) {
            format = "datetime";
        }

        ZoneId zoneId = ZoneId.of(timezone);
        LocalDateTime now = LocalDateTime.now(zoneId);

        DateTimeFormatter formatter = switch (format.toLowerCase()) {
            case "date" -> DATE_FORMATTER;
            case "time" -> TIME_FORMATTER;
            default -> DEFAULT_FORMATTER;
        };

        return String.format("时区：%s，当前时间：%s", timezone, now.format(formatter));
    }

    @Tool(description = "计算两个日期之间的差值", returnDirect = false)
    public String calculateDateDiff(
            @ToolParam(description = "开始日期，格式 yyyy-MM-dd") String startDate,
            @ToolParam(description = "结束日期，格式 yyyy-MM-dd") String endDate) {
        try {
            LocalDateTime start = LocalDateTime.parse(startDate + " 00:00:00", DEFAULT_FORMATTER);
            LocalDateTime end = LocalDateTime.parse(endDate + " 00:00:00", DEFAULT_FORMATTER);
            
            long days = java.time.Duration.between(start, end).toDays();
            long weeks = days / 7;
            long months = days / 30;
            
            return String.format("从 %s 到 %s：相差 %d 天（约 %d 周或 %d 个月）", 
                    startDate, endDate, Math.abs(days), Math.abs(weeks), Math.abs(months));
        } catch (Exception e) {
            return "日期格式错误，请使用 yyyy-MM-dd 格式";
        }
    }
}
