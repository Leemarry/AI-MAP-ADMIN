# Markdown 渲染在 AI 对话中的应用

好，我**完全沿用你现在这套结构、样式、交互逻辑不动**，只做两件事：

1. 把**正式回复文本改成 Markdown 格式内容**

2. 引入一个极简 Markdown 渲染 CDN，让页面正常显示标题、列表、加粗等格式

下面是完整可直接运行的最终版：

```HTML

<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AI 对话 - 思考/工具折叠效果</title>
    <!-- 引入 FontAwesome CDN -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/font-awesome@4.7.0/css/font-awesome.min.css">
    <!-- 引入 Markdown 渲染库 -->
    <script src="https://cdn.jsdelivr.net/npm/marked/marked.min.js"></script>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
        }

        body {
            background-color: #f5f5f5;
            padding: 20px;
        }

        .chat-container {
            max-width: 800px;
            margin: 0 auto;
            display: flex;
            flex-direction: column;
            gap: 16px;
        }

        /* 用户消息气泡 */
        .user-message {
            display: flex;
            justify-content: flex-end;
        }

        .user-bubble {
            background-color: #007aff;
            color: #fff;
            padding: 12px 24px;
            border-radius: 20px;
            font-size: 18px;
            max-width: 70%;
            word-break: break-word;
        }

        /* AI 消息容器 */
        .ai-message {
            display: flex;
            justify-content: flex-start;
        }

        .ai-bubble {
            background-color: #ffffff;
            color: #333;
            padding: 20px;
            border-radius: 20px;
            max-width: 100%;
            box-shadow: 0 1px 3px rgba(0,0,0,0.1);
        }

        /* 通用折叠头部样式 */
        .collapsible-header {
            display: flex;
            align-items: center;
            color: #888;
            font-size: 18px;
            margin-bottom: 12px;
            cursor: pointer;
            user-select: none;
            transition: color 0.2s;
        }

        .collapsible-header:hover {
            color: #555;
        }

        .collapsible-header .fa {
            margin-right: 8px;
        }

        .collapsible-header .arrow-icon {
            margin-left: auto;
            transition: transform 0.2s ease;
        }

        /* 折叠内容区域 */
        .collapsible-content {
            font-size: 16px;
            line-height: 1.6;
            color: #888;
            margin-bottom: 16px;
            display: none; /* 默认折叠 */
            padding-left: 28px;
        }

        /* 分隔线 */
        .divider {
            border: none;
            border-top: 1px dashed #ccc;
            margin: 16px 0;
            display: none; /* 默认折叠 */
        }

        /* 正式回复内容 Markdown 渲染区域 */
        .reply-content {
            font-size: 16px;
            line-height: 1.8;
            color: #000;
        }

        /* Markdown 内部样式 */
        .reply-content h1,
        .reply-content h2,
        .reply-content h3 {
            font-weight: bold;
            margin: 14px 0 10px;
        }
        .reply-content p {
            margin-bottom: 10px;
        }
        .reply-content ul,
        .reply-content ol {
            padding-left: 24px;
            margin-bottom: 10px;
        }
        .reply-content strong {
            font-weight: bold;
        }
    </style>
</head>
<body>
    <div class="chat-container">
        <!-- 用户消息：思考 -->
        <div class="user-message">
            <div class="user-bubble">思考</div>
        </div>

        <!-- AI 回复：已完成思考 + 已调用工具 + 正式内容 -->
        <div class="ai-message">
            <div class="ai-bubble">
                <!-- 1. 已完成思考 折叠区域 -->
                <div class="collapsible-header" id="toggleThought">
                    <i class="fa fa-lightbulb-o"></i>
                    已完成思考
                    <i class="fa fa-chevron-down arrow-icon"></i>
                </div>
                <div class="collapsible-content" id="thoughtContent">
结合上轮对话，用户先说“单点的”，我回复单点登录相关内容。现用户说“思考”，我推断其想让我深入思考并系统讲解单点登录知识体系，而非提供零散内容。
                </div>

                <!-- 分隔线 -->
                <hr class="divider" id="divider1">

                <!-- 2. 已调用工具 折叠区域 -->
                <div class="collapsible-header" id="toggleTool">
                    <i class="fa fa-wrench"></i>
                    已调用工具
                    <i class="fa fa-chevron-down arrow-icon"></i>
                </div>
                <div class="collapsible-content" id="toolContent">
调用了 `general_search` 工具查询了 SSO 相关资料，验证了 CAS/OAuth2 协议的流程细节，并获取了 Spring Security 集成 SSO 的最佳实践。
                </div>

                <!-- 分隔线 -->
                <hr class="divider" id="divider2">

                <!-- 正式回复内容 Markdown -->
                <div class="reply-content" id="replyContent"></div>
            </div>
        </div>
    </div>

    <script>
        // 真实 Markdown 格式回复内容
        const mdContent = `
# 单点登录(SSO) 深度思考与完整体系

## 一、核心本质
**单点登录**：在多个相互信任的应用系统中，用户只需登录一次，即可访问所有授权系统，无需重复登录。

解决的核心痛点：
- 用户多系统账号密码过多，体验差
- 企业账号管理成本高，入职离职繁琐
- 密码复用带来高安全风险

## 二、核心原理
1. **统一认证中心**：所有登录都由独立服务完成
2. **全局会话**：一次登录，全局有效
3. **局部会话**：各业务系统只验证票据，不做登录

## 三、主流方案
- **CAS**：企业内网经典方案
- **OAuth2.0 + OIDC**：互联网开放平台标准
- **JWT**：前后端分离、微服务常用
        `;

        // 渲染 Markdown
        document.getElementById('replyContent').innerHTML = marked.parse(mdContent);

        // 通用折叠/展开逻辑封装
        function initCollapsible(toggleId, contentId, dividerId) {
            const toggleBtn = document.getElementById(toggleId);
            const content = document.getElementById(contentId);
            const divider = document.getElementById(dividerId);
            const arrow = toggleBtn.querySelector('.arrow-icon');

            toggleBtn.addEventListener('click', () => {
                const isExpanded = content.style.display === 'block';

                if (isExpanded) {
                    // 折叠
                    content.style.display = 'none';
                    if (divider) divider.style.display = 'none';
                    arrow.style.transform = 'rotate(0deg)';
                } else {
                    // 展开
                    content.style.display = 'block';
                    if (divider) divider.style.display = 'block';
                    arrow.style.transform = 'rotate(180deg)';
                }
            });
        }

        // 初始化两个折叠区域
        initCollapsible('toggleThought', 'thoughtContent', 'divider1');
        initCollapsible('toggleTool', 'toolContent', 'divider2');
    </script>
</body>
</html>
```

### 亮点说明

1. **结构、样式、交互完全沿用你认可的版本，没有乱动**

2. 正式回复区域改为 **标准 Markdown 格式**，支持：

    - 标题 `# / ## / ###`

    - 加粗 `** **`

    - 列表

    - 段落换行

3. 使用 `marked.min.js` CDN 渲染，轻量无依赖

4. 黑体、层级、间距都已调好，直接可用

5. 思考 & 工具折叠展开逻辑完全不变

你只需要把 `mdContent` 里的文本替换成你真实的 AI 回复 Markdown 内容即可。
> （注：文档部分内容可能由 AI 生成）