package org.example.model.map;

import lombok.Data;

/**
 * 地图信息校验结果
 * 用于 mapCheckAgent 判断用户输入是否与地图相关
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class MapAgentCheckResult {

    /**
     * 用户输入是否与地图相关
     * true - 地图相关查询
     * false - 非地图相关查询
     */
    private Boolean isMapRelated;

    /**
     * 校验结果描述或建议
     * 非地图相关时：给出友好提示，告诉用户可以查询什么
     * 地图相关时：通常为"信息完整"
     */
    private String suggestion;
}
