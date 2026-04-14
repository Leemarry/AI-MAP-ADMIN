package org.example.model.map;

import lombok.Data;

/**
 * GeoJSON 数据处理请求
 * 用于前端上传数据后进行校验和处理
 *
 * @author MPA
 * @version 1.0.0
 */
@Data
public class GeoJsonProcessRequest {

    /**
     * 用户上传的原始数据字符串
     * 可以是标准 GeoJSON、伪 GeoJSON 或其他格式的地理数据字符串
     */
    private String data;

    /**
     * 处理模式
     * - validate_only: 仅校验数据有效性，不处理
     * - process: 校验并处理数据，转换为标准 GeoJSON
     */
    private String mode;
}
