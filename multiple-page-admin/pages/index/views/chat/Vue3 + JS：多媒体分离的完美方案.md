# Vue3 + JS：多媒体分离的完美方案

结合你 **Vue3 + JS、支持多图/多视频/多文件、后端三类模型分开、多接口拆分** 的实际场景，直接给你**最简、最好维护、完美适配业务**的方案。

---

## 一、最终结论（直接用）

不要用一个变量混装，也不要零散写三个独立零散变量。

✅ 最佳设计：

1. 单独一个文本变量

2. **一个对象，里面三个数组**，分别存 图片、视频、普通文件

```JavaScript

// 输入文本
const content = ref('')

// 统一附件容器 【重点】
const attach = ref({
  images: [],   // 图片数组 支持多张
  videos: [],   // 视频数组 支持多个
  files: []     // 普通文件 文档/压缩包等 多个
})
```

完全贴合你现状：

- JS 无TS、简单好写

- 支持**多图片、多视频、多文件**

- 和你后端「图片模型/视频模型/文本模型」一一对应

- 后续加类型（音频等）直接加字段就行，扩展性拉满

---

## 二、为什么不推荐另外两种

1. ❌ 只一个数组全部放一起

图片/视频/文件混着，发送时要循环判断后缀、类型，代码脏乱，后端拆接口超级麻烦。

1. ❌ 定义三个独立单独变量

```JavaScript

const imageList = ref([])
const videoList = ref([])
const fileList = ref([])
```

变量散乱，清空、回显、传参、重置都要写三遍，维护差。

---

## 三、Vue3 完整 JS 基础代码

```Plain Text

<script setup>
import { ref } from 'vue'

// 聊天文本
const content = ref('')

// 附件统一管理 多文件场景
const attach = ref({
  images: [],
  videos: [],
  files: []
})

// 图片上传 添加
function handleImgUpload(fileList) {
  attach.value.images.push(...fileList)
}

// 视频上传 添加
function handleVideoUpload(fileList) {
  attach.value.videos.push(...fileList)
}

// 普通文件上传 添加
function handleFileUpload(fileList) {
  attach.value.files.push(...fileList)
}

// 删除单张图片
function delImg(index) {
  attach.value.images.splice(index, 1)
}
// 视频、文件删除同理
</script>
```

---

## 四、发送逻辑（完美适配后端多接口）

你的后端规则：

- 图片 → 图片大模型接口

- 视频 → 视频大模型接口

- 文本+普通文件 → 文本大模型

### 业务规则约定

- 只要有图片：走**图片接口**，携带文本 + 图片数组

- 只要有视频：走**视频接口**，携带文本 + 视频数组

- 无图无视频：走**文本接口**，携带文本 + 普通文件数组

产品常规逻辑：不允许同时发 图片+视频，避免模型冲突

```JavaScript

async function send() {
  // 1. 优先判断图片
  if (attach.value.images.length > 0) {
    // 调用 图片大模型接口
    await aiImageApi({
      content: content.value,
      images: attach.value.images
    })
  } 
  // 2. 判断视频
  else if (attach.value.videos.length > 0) {
    // 调用 视频大模型接口
    await aiVideoApi({
      content: content.value,
      videos: attach.value.videos
    })
  } 
  // 3. 纯文本 / 普通文件
  else {
    // 调用 文本大模型接口
    await aiTextApi({
      content: content.value,
      files: attach.value.files
    })
  }

  // 发送后清空
  content.value = ''
  attach.value.images = []
  attach.value.videos = []
  attach.value.files = []
}
```

---

## 五、如果产品允许「同时传图+文件」混合

只需要微调判断逻辑：

- 图片、视频单独走专属模型

- 普通文件永远跟随**文本模型**

结构完全不用改，前端改动极小。

---

## 六、优势总结（完全匹配你的需求）

1. 纯 JS 写法，无TS、无复杂类型

2. 数组结构，天然支持**多张、多个视频、多个文件**

3. 分类隔离，和后端三个模型、三个接口完美对齐

4. 统一 `attach` 对象，重置、清空、回显、传参极简

5. 后期扩展：加音频、压缩包，只需要加 `audios:[]`

6. 删除、预览、限制数量、格式校验，按分类单独控制，逻辑清晰

---

## 七、极简精简版（你直接复制就能用）

```JavaScript

const content = ref('')
const attach = ref({
  images: [],
  videos: [],
  files: []
})
```

就这两行核心变量，全部搞定你的上传+发送+多接口拆分需求。
> （注：文档部分内容可能由 AI 生成）