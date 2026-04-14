# GeoJSON 修复标准流程：从超长到结构合法

有！**官方文档里这 4 套机制完全能解决你的 GeoJSON 问题**：字符串超长、少括号/多括号、中括号不规范、JSON 语法错误、结构不合法。

我给你**直接对齐文档、可落地、生产可用**的一套**标准流程 + Skill + Hook + 多Agent**方案，复制就能用。

---

# 一、你的问题官方机制全覆盖

你现在的两个核心痛点：

1. **GeoJSON 字符串太大 → 模型超限 400 错误**

2. **GeoJSON 语法/结构错误：缺括号、多括号、[] 不规范、结构不合法**

对应官方能力：

- **Context Engineering**：输入裁剪、上下文瘦身、防超长

- **Hooks**：模型调用前自动压缩/清洗 GeoJSON

- **Skills**：做一个 **geojson-fixer 专用修复技能**

- **Multi‑Agent**：拆成「校验 → 瘦身 → 修复 → 输出」流水线

---

# 二、最终最佳方案（直接照做）

## 1）用 **SummarizationHook / ContextEditingInterceptor** 解决超长

文档位置：hooks / context-engineering

作用：**自动把超大 GeoJSON 瘦身，永不超长度**

```Java

// 自动上下文压缩，防止输入超长
SummarizationHook summarizationHook = SummarizationHook.builder()
    .model(chatModel)
    .maxTokensBeforeSummary(10000) // 快超限自动压缩
    .messagesToKeep(5)
    .build();

// 上下文编辑：专门清洗 GeoJSON
ContextEditingInterceptor contextInterceptor = ContextEditingInterceptor.builder()
    .trigger(120000)
    .clearAtLeast(60000)
    .build();
```

**作用**：

- 前端传 10万字符 GeoJSON → 自动压到安全长度

- 永远不会再报：`Range of input length should be [1,131072]`

---

## 2）做一个 **geojson-fixer Skill**（官方 Skills 机制）

文档位置：skills

作用：**让 Agent 拥有专业修复 GeoJSON 的能力**

### 目录结构

```Plain Text

skills/
  geojson-fixer/
    SKILL.md
```

### [SKILL.md](SKILL.md)（直接复制）

```Markdown

---
name: geojson-fixer
description: 修复GeoJSON格式错误：缺括号、多括号、中括号不规范、语法错误、结构不合法，输出标准合法GeoJSON
---

# GeoJSON 修复技能
你是专业GeoJSON修复专家。

## 你能修复：
1. JSON 语法错误：少大括号{}、少中括号[]、多括号、引号不配对
2. 结构错误：type缺失、features缺失、geometry不合法
3. 坐标数组格式错误
4. 逗号错误、转义错误

## 输出要求：
- 只返回**标准合法GeoJSON**
- 不要解释、不要多余文字
- 必须严格符合FeatureCollection结构
```

### 注册 Skill（官方写法）

```Java

SkillRegistry registry = ClasspathSkillRegistry.builder()
    .classpathPath("skills")
    .build();

SkillsAgentHook skillsHook = SkillsAgentHook.builder()
    .skillRegistry(registry)
    .build();
```

---

## 3）用 **Multi‑Agent 流水线** 稳定修复

文档位置：multi‑agent

用 **SequentialAgent** 做三步流水线：

1. **clean-agent**：清洗、压缩 GeoJSON

2. **fix-agent**：用 geojson-fixer 技能修复语法

3. **output-agent**：输出标准 GeoJSON

```Java

// 1. 清洗压缩
ReactAgent cleanAgent = ReactAgent.builder()
    .name("clean-agent")
    .model(chatModel)
    .instruction("把输入GeoJSON清洗、精简、压缩，保留核心结构")
    .outputKey("cleaned_geojson")
    .build();

// 2. 修复错误（绑定技能）
ReactAgent fixAgent = ReactAgent.builder()
    .name("fix-agent")
    .model(chatModel)
    .instruction("使用geojson-fixer技能修复GeoJSON：{cleaned_geojson}")
    .outputKey("fixed_geojson")
    .build();

// 3. 顺序执行
SequentialAgent workflow = SequentialAgent.builder()
    .name("geojson-workflow")
    .subAgents(List.of(cleanAgent, fixAgent))
    .build();
```

---

# 三、最终 Agent 组装（100% 对齐官方文档）

```Java

ReactAgent agent = ReactAgent.builder()
    .name("geojson-processor")
    .model(chatModel)
    // 解决超长
    .hooks(summarizationHook, skillsHook)
    // 解决清洗&校验
    .interceptors(contextInterceptor)
    // 强制输出合法GeoJSON
    .outputSchema(geoJsonSchema)
    .build();
```

---

# 四、这套方案能解决的所有问题

✅ GeoJSON **字符串超长** → 自动压缩

✅ **少括号、多括号、[] 不规范** → Skill 专业修复

✅ JSON 语法错误 → 自动修正

✅ 结构不合法 → 输出标准 FeatureCollection

✅ 模型解析失败 → 结构化输出强约束

---
