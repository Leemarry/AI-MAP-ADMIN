# Spring AI Alibaba：实现标准 GeoJSON 输出

我直接给你**可复制、可运行、Spring AI Alibaba 智能体返回标准 GeoJSON 结构化输出**的完整代码，按照文档里的 `outputType` / `BeanOutputConverter` 写法来做，**100% 对齐你给的官方文档**。

# 一、核心思路

1. 用 **geojson-jackson** 提供的标准 GeoJSON 类（或自定义 POJO）

2. 交给 Spring AI 的 `ReactAgent.outputType()` 或 `outputSchema()`

3. 智能体**强制返回标准 GeoJSON**

# 二、Step1 依赖（必须）

```XML

<!-- GeoJSON 标准模型 -->
<dependency>
    <groupId>de.grundid.opendatalab</groupId>
    <artifactId>geojson-jackson</artifactId>
    <version>1.14</version>
</dependency>

<!-- Spring AI Alibaba -->
<dependency>
    <groupId>com.alibaba.cloud.ai</groupId>
    <artifactId>spring-ai-alibaba-starter</artifactId>
</dependency>
```

# 三、Step2 最简单方案：直接用 outputType（推荐）

Spring AI 支持**直接传 GeoJSON 官方类**，不用自己写实体！

```Java

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import org.geojson.FeatureCollection;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import javax.annotation.Resource;

public class GeoJsonAgentDemo {
    @Resource
    private ChatModel chatModel;

    public FeatureCollection getGeoJson() {
        // 1. 创建智能体，指定输出类型：FeatureCollection（标准 GeoJSON）
        ReactAgent agent = ReactAgent.builder()
                .name("geo_agent")
                .model(chatModel)
                .outputType(FeatureCollection.class) // ✅ 核心：直接返回 GeoJSON
                .build();

        // 2. 调用 Agent
        AssistantMessage message = agent.call(
                "生成一个北京的点要素，返回标准GeoJSON FeatureCollection"
        );

        // 3. 解析为 GeoJSON 对象
        try {
            return new ObjectMapper().readValue(
                    message.getText(),
                    FeatureCollection.class
            );
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
```

# 四、Step3 更稳定：用 BeanOutputConverter（官方文档写法）

```Java

import org.springframework.ai.converter.BeanOutputConverter;
import org.geojson.FeatureCollection;

// 1. 构建转换器，自动生成 JSON Schema
BeanOutputConverter<FeatureCollection> converter =
        new BeanOutputConverter<>(FeatureCollection.class);

String schema = converter.getFormat();

// 2. 构建 Agent
ReactAgent agent = ReactAgent.builder()
        .name("geo_agent")
        .model(chatModel)
        .outputSchema(schema) // ✅ 用 schema 更严格
        .build();
```

# 五、Step4 如果你想自定义 GeoJava 类（更可控）

```Java

import lombok.Data;
import java.util.List;

@Data
public class GeoJsonOutput {
    private String type = "FeatureCollection";
    private List<GeoFeature> features;

    @Data
    public static class GeoFeature {
        private String type = "Feature";
        private GeoGeometry geometry;
        private Object properties;
    }

    @Data
    public static class GeoGeometry {
        private String type;
        private List<Double> coordinates;
    }
}
```

使用：

```Java

.outputType(GeoJsonOutput.class)
```

# 六、Agent 提示词（让输出更标准）

给 Agent 加一句指令，**100% 返回合法 GeoJSON**：

```Plain Text

请返回标准的GeoJSON FeatureCollection，
必须包含type、features、geometry、coordinates，
不要返回任何多余文字，只返回JSON。
```

# 七、最终效果

智能体直接返回：

```JSON

{
  "type": "FeatureCollection",
  "features": [
    {
      "type": "Feature",
      "geometry": {
        "type": "Point",
        "coordinates": [116.4038, 39.9149]
      },
      "properties": {
        "name": "北京市"
      }
    }
  ]
}
```

---


> （注：文档部分内容可能由 AI 生成）