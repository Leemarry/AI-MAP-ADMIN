package org.example.model.map;

import lombok.Data;
import org.geojson.FeatureCollection;

/**
 * GeoJSON 数据处理响应
 * 返回数据校验和处理结果
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class GeoJsonProcessResponse {

    /**
     * 数据是否有效
     * true - 数据有效或已处理成功
     * false - 数据无效或处理失败
     */
    private Boolean valid;

    /**
     * 处理后的 GeoJSON 数据
     * 当 mode=process 且 valid=true 时返回标准化的 GeoJSON FeatureCollection
     */
    private FeatureCollection processed;

    /**
     * 结果描述信息
     * 成功时返回"数据有效"或"数据已处理为标准 GeoJSON"
     * 失败时返回错误原因
     */
    private String message;
}
