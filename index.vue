<template>
  <div class="container chat-page">
    <div class="main-layout">
      <div class="left-panel">
        <div v-if="sessionTitle" class="session-title-bar">
          {{ sessionTitle }}
        </div>
        <div class="chat-container" id="chatContainer" ref="scrollContainer">
          <div class="ai-message">
            <strong>🧑‍🏫: </strong>
            <span style="font-size: 14px"
              >Hi, 我是智能助手，有什么可以帮助您？</span
            >
          </div>
          <div v-for="(item, index) in messageList" :key="index">
            <div v-if="item.type === 'user'" class="user-message-box">
              <div class="user-message">
                <strong>🦸: </strong>
                <span style="font-size: 14px">{{ item.text }}</span>
              </div>
            </div>
            <div v-if="item.type === 'ai'" class="ai-message">
              <strong>🧑‍🏫: </strong>
              <div
                v-if="item.loading && !item.accumulatedText"
                class="loading-inline"
              >
                <span class="loading-dot"></span>
                <span class="loading-dot"></span>
                <span class="loading-dot"></span>
              </div>
              <div
                v-if="item.accumulatedText || !item.loading"
                class="base-markdown-body"
                v-html="renderMarkdown(item.accumulatedText || '')"
              ></div>
            </div>
          </div>
        </div>
        <TChatBox
          v-model="userMessage"
          :model-value.sync="ragCode"
          :model-options="rags"
          :thinking="eventThinking"
          :file-list="uploadedFiles"
          :prompt-list="promptList"
          :enable-drag="true"
          @send="handleChatSend"
          @model-change="handleModelChange"
          @think-toggle="handleThinkToggle"
          @remove-file="handleRemoveUploadedFile"
          @prompt-click="handlePromptClick"
          @drop="handleFileDrop"
        />
      </div>

      <div class="right-panel">
        <div class="file-list-header">
          <h3>文件列表</h3>
          <span class="file-list-header-actions">
            <input
              ref="uploadInput"
              type="file"
              multiple
              style="display: none"
              @change="onUploadInputChange"
            />
            <el-button
              size="mini"
              type="success"
              :loading="uploading"
              @click="triggerUploadInput"
            >
              {{ uploading ? "上传中..." : "上传" }}
            </el-button>
            <el-button
              size="mini"
              type="primary"
              @click="scanFiles"
              :loading="scanning"
            >
              {{ scanning ? "扫描中..." : "刷新" }}
            </el-button>
          </span>
        </div>
        <div class="file-list-container" v-loading="scanning">
          <div v-if="fileList.length === 0 && !scanning" class="empty-tip">
            暂无文件，点击刷新按钮扫描文件
          </div>
          <template v-else>
            <div class="file-list">
              <div
                v-for="(file, index) in paginatedFileList"
                :key="(fileListPage - 1) * fileListPageSize + index"
                class="file-item"
                :class="{ 'new-file': isNewFile(file.filePath) }"
              >
                <div class="file-name">
                  <i :class="getFileIcon(file)"></i>
                  {{ file.fileName }}
                </div>
                <div class="file-info">
                  <span class="file-size">{{
                    formatFileSize(file.fileSize)
                  }}</span>
                  <span class="file-time">{{
                    formatTime(file.lastModified)
                  }}</span>
                </div>
                <div class="file-actions-overlay">
                  <el-button
                    type="primary"
                    size="small"
                    icon="el-icon-download"
                    @click.stop="downloadFile(file)"
                  >
                    下载
                  </el-button>
                  <el-button
                    type="primary"
                    size="small"
                    icon="el-icon-document-copy"
                    @click.stop="quoteFile(file)"
                  >
                    引用
                  </el-button>
                </div>
              </div>
            </div>
            <el-pagination
              v-if="fileList.length > fileListPageSize"
              class="file-list-pagination"
              small
              layout="prev, pager, next"
              :current-page="fileListPage"
              :page-size="fileListPageSize"
              :total="fileList.length"
              @current-change="fileListPage = $event"
            />
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { listType } from "@/api/system/type";
import hljs from "highlight.js";
import * as echarts from "echarts";
import MarkdownIt from "markdown-it";
import "highlight.js/styles/lightfair.css";
import markdownItMathjax3 from "markdown-it-mathjax3";
import markdownItContainer from "markdown-it-container";
import markdownItClass from "markdown-it-class";
import loadingGif from "@/assets/images/ai/loading.svg";
import {
  scanFiles as scanFilesApi,
  getSession as getSessionApi,
  downloadScannedFile as downloadScannedFileApi,
  uploadScannedFile as uploadScannedFileApi,
} from "@/api/system/chat";
import { blobValidate } from "@/utils/ruoyi";
import { getToken } from "@/utils/auth";
import TChatBox from "./components/TChatBox.vue";

export default {
  name: "App",
  components: {
    TChatBox,
  },
  data() {
    return {
      messageList: [],
      userMessage: "",
      loadingGif,
      chatId: new Date().getTime(),
      ragCode: "",
      rags: [],
      markDown: null,
      echartsData: {},
      renderedCharts: new Set(),
      fileList: [],
      fileListPage: 1,
      fileListPageSize: 10,
      newFilePaths: new Set(),
      scanning: false,
      scanPath: "",
      uploading: false,
      eventAbortController: null,
      sessionId: null,
      eventThinking: false,
      sessionTitle: "",
      uploadedFiles: [
        // {
        //   fileName: "需求文档.pdf",
        //   fileSize: 1024 * 1024 * 2.5,
        //   fileType: "application/pdf",
        // },
        // { fileName: "设计稿.png", fileSize: 1024 * 512, fileType: "image/png" },
        // {
        //   fileName: "接口文档.docx",
        //   fileSize: 1024 * 256,
        //   fileType: "application/docx",
        // },
        // {
        //   fileName: "数据表.xlsx",
        //   fileSize: 1024 * 128,
        //   fileType: "application/xlsx",
        // },
        // {
        //   fileName: "代码规范.md",
        //   fileSize: 1024 * 64,
        //   fileType: "text/markdown",
        // },
      ],
      promptList: [
        { tag: "summary", tagName: "总结", color: "#007bff" },
        { tag: "translate", tagName: "翻译", color: "#28a745" },
        { tag: "code", tagName: "写代码", color: "#dc3545" },
        { tag: "explain", tagName: "解释", color: "#ffc107" },
        { tag: "optimize", tagName: "优化", color: "#17a2b8" },
        { tag: "debug", tagName: "调试", color: "#6f42c1" },
        { tag: "test", tagName: "测试", color: "#fd7e14" },
        { tag: "doc", tagName: "写文档", color: "#20c997" },
      ],
    };
  },

  computed: {
    paginatedFileList() {
      const start = (this.fileListPage - 1) * this.fileListPageSize;
      return this.fileList.slice(start, start + this.fileListPageSize);
    },
  },

  created() {
    this.getRags();
    this.scanFiles();
    this.fetchSessionThenSubscribe();
    this.markDown = new MarkdownIt({
      html: true,
      linkify: true,
      typographer: true,
      highlight: function (str, lang) {
        if (lang && hljs.getLanguage(lang)) {
          try {
            return (
              '<pre class="language-code"><code>' +
              hljs.highlight(lang, str, true).value +
              "</code></pre>"
            );
          } catch (__) {}
        }
        return (
          '<pre class="language-code"><code>' +
          this.markDown.utils.escapeHtml(str) +
          "</code></pre>"
        );
      },
    });
    this.markDown.use(markdownItClass, {
      table: ["markdown-table"],
      th: ["table-header"],
      td: ["table-cell"],
    });
    this.markDown.use(markdownItMathjax3);
    this.markDown.use(markdownItContainer, "echarts", {
      render: (tokens, idx) => {
        const m = tokens[idx].info.trim().match(/^echarts\s+(.*)$/);
        if (m) {
          if (tokens[idx].nesting === 1) {
            try {
              let data = m[1],
                cloneData = JSON.parse(JSON.stringify(data)),
                isEnd = false;
              if (data.endsWith(":::")) {
                data = data.slice(0, -3);
                isEnd = true;
              }
              const chartId =
                data.match(/"id"\s*:\s*"([^"]+)"/)?.[1] || Date.now();
              let chartsElement = `<div style="text-align:center;">
                  <img class="loading" style="width: 30px;" src="${loadingGif}" alt=""><br/><br/>
                  <div>图表加载中</div>
              </div>`;
              try {
                const parsedData = JSON.parse(data);
                if (parsedData && parsedData.id && parsedData.option) {
                  this.echartsData[parsedData.id] = parsedData;
                  this.initOrUpdateChart(parsedData.id, isEnd);
                }
              } catch (jsonError) {
                if (
                  jsonError instanceof SyntaxError &&
                  cloneData.endsWith(":::")
                ) {
                  chartsElement = `<div>图表数据异常！</div>`;
                }
              }
              return `<div id="echarts_content_${chartId}" class="echarts-container">
                  ${chartsElement}
              </div>`;
            } catch (error) {
              return `<div><div class="error-message">图表处理失败</div></div>`;
            }
          } else {
            return `</div>\n`;
          }
        }
        return "";
      },
      validate: function (params) {
        return params.trim().match(/^echarts\s+/);
      },
    });
  },

  watch: {
    messageList: {
      handler() {
        this.$nextTick(() => {
          if (this.$refs.scrollContainer) {
            this.$refs.scrollContainer.scrollTop =
              this.$refs.scrollContainer.scrollHeight;
          }
        });
      },
      deep: true,
    },
  },

  beforeDestroy() {
    this.abortEventSubscription();
  },

  methods: {
    getRags() {
      listType({
        pageNum: 1,
        pageSize: 10000,
      }).then((response) => {
        const rags = [];
        (response.rows || []).forEach((item) => {
          rags.push({ value: item.code, label: item.name });
        });
        this.ragCode = "";
        this.rags = rags;
      });
    },

    initOrUpdateChart(chartId, isEnd) {
      this.$nextTick(() => {
        try {
          const chartElement = document.getElementById(
            "echarts_content_" + chartId
          );
          if (!chartElement) {
            return;
          }

          const chartData = this.echartsData[chartId];
          if (!chartData || !chartData.option) {
            return;
          }

          let chartInstance = echarts.getInstanceByDom(chartElement);

          if (!chartInstance) {
            chartInstance = echarts.init(chartElement, null, {
              renderer: "canvas",
              width: "auto",
              height: "auto",
            });

            chartInstance.setOption(
              {
                ...chartData.option,
                animation: chartData.option.animation ?? false,
              },
              {
                notMerge: true,
                lazyUpdate: true,
              }
            );
          } else {
            chartData?.option &&
              chartInstance.setOption(chartData.option, {
                notMerge: false,
                lazyUpdate: true,
                silent: true,
                animation: {
                  duration: 300,
                  easing: "cubicOut",
                },
              });
          }

          isEnd && this.renderedCharts.add(chartId);
        } catch (error) {
          console.error("渲染图表失败:", error);
        }
      });
    },

    renderMarkdown(text) {
      return this.markDown.render(text);
    },

    sendMessage() {
      if (!this.userMessage.trim()) return;
      this.messageList.push({
        type: "user",
        text: this.userMessage,
      });

      const aiMessage = {
        type: "ai",
        accumulatedText: "",
        loading: true,
      };
      this.messageList.push(aiMessage);

      this.fetchAi();
      this.userMessage = "";
    },

    async fetchAi() {
      this.eventThinking = true;
      this.echartsData = {};
      this.renderedCharts.clear();

      try {
        const response = await fetch("/prod-api/system/chat/opencode/stream", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: "Bearer " + getToken(),
          },
          body: JSON.stringify({
            text: this.messageList[this.messageList.length - 2].text,
            chatId: this.chatId,
            ragCode: this.ragCode,
            dataChat: 2,
          }),
        });

        if (!response.ok) {
          throw new Error("网络响应错误");
        }

        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = "";

        const processDataLine = (line, isContinuation = false) => {
          if (isContinuation) {
            if (line.length > 0) {
              const lastAiMsg = this.messageList[this.messageList.length - 1];
              if (lastAiMsg && lastAiMsg.type === "ai") {
                lastAiMsg.accumulatedText += "\n" + line;
                lastAiMsg.loading = false;
              }
            }
            return true;
          }
          if (!line.startsWith("data:")) return false;
          const text = line.slice(5).trim();
          if (!text) return true;

          if (text === "[STREAM_START]") return true;
          if (text === "[STEP_START]") return true;
          if (text === "[STEP_FINISH]" || text.startsWith("[STEP_FINISH]"))
            return true;
          if (text === "[STREAM_END]") {
            this.scanFiles();
            this.eventThinking = false;
            const lastAiMsg = this.messageList[this.messageList.length - 1];
            if (lastAiMsg && lastAiMsg.type === "ai") {
              lastAiMsg.loading = false;
            }
            return true;
          }

          const lastAiMsg = this.messageList[this.messageList.length - 1];
          if (lastAiMsg && lastAiMsg.type === "ai") {
            lastAiMsg.accumulatedText += lastAiMsg.accumulatedText.length
              ? "\n" + text
              : text;
            lastAiMsg.loading = false;
          }
          return true;
        };

        const trimLine = (s) => s.replace(/\r$/, "").trimEnd();
        let inDataBlock = false;

        const processBufferLines = (buf) => {
          let lineEnd = buf.indexOf("\n");
          while (lineEnd !== -1) {
            const line = trimLine(buf.slice(0, lineEnd));
            buf = buf.slice(lineEnd + 1);
            if (line.length === 0) {
              inDataBlock = false;
              lineEnd = buf.indexOf("\n");
              continue;
            }
            if (line.startsWith("data:")) {
              processDataLine(line, false);
              inDataBlock = true;
            } else if (inDataBlock) {
              processDataLine(line, true);
            }
            lineEnd = buf.indexOf("\n");
          }
          return buf;
        };

        while (true) {
          const { value, done } = await reader.read();
          if (done) {
            this.eventThinking = false;
            const lastAiMsg = this.messageList[this.messageList.length - 1];
            if (lastAiMsg && lastAiMsg.type === "ai") {
              lastAiMsg.loading = false;
            }
            if (value) {
              buffer += decoder.decode(value, { stream: false });
            }
            if (buffer) {
              buffer = processBufferLines(buffer);
            }
            break;
          }

          buffer += decoder.decode(value, { stream: true });
          buffer = processBufferLines(buffer);
        }
      } catch (error) {
        console.error("Error:", error);
        this.eventThinking = false;
        const lastAiMsg = this.messageList[this.messageList.length - 1];
        if (lastAiMsg && lastAiMsg.type === "ai") {
          lastAiMsg.loading = false;
          lastAiMsg.accumulatedText = "发生错误: " + error.message;
        }
      }
    },

    abortEventSubscription() {
      if (this.eventAbortController) {
        this.eventAbortController.abort();
        this.eventAbortController = null;
      }
    },

    async fetchSessionThenSubscribe() {
      try {
        const res = await getSessionApi(this.chatId);
        const wrap = res && res.data;
        const data = wrap && wrap.data;
        if (data && data.f === 1 && data.c && data.c.sessionId) {
          this.sessionId = data.c.sessionId;
        }
      } catch (e) {
        console.error("创建 session 失败:", e);
      }
      this.subscribeEvent(this.chatId);
    },

    subscribeEvent(conversationId) {
      if (!conversationId) return;
      this.eventAbortController = new AbortController();
      const url = `/prod-api/system/chat/opencode/event?conversationId=${encodeURIComponent(
        conversationId
      )}`;

      fetch(url, {
        method: "GET",
        headers: {
          Accept: "text/event-stream",
          Authorization: "Bearer " + getToken(),
        },
        signal: this.eventAbortController.signal,
      })
        .then((response) => {
          if (!response.ok) return;
          const reader = response.body.getReader();
          const decoder = new TextDecoder();
          let buffer = "";
          const trimLine = (s) => s.replace(/\r$/, "").trimEnd();

          const processEventData = (data) => {
            if (!data || !data.trim()) return;
            try {
              const obj = JSON.parse(data.trim());
              const payload = obj.payload || {};
              const payloadType = payload.type || null;
              const properties = payload.properties || {};
              const part = properties.part || {};

              if (payloadType === "server.heartbeat") return;

              if (payloadType === "session.status" && properties.status) {
                this.eventThinking = properties.status.type === "busy";
              } else if (payloadType === "session.idle") {
                this.eventThinking = false;
              }

              if (payloadType === "session.updated" && properties.info) {
                this.sessionTitle =
                  properties.info.title ||
                  properties.info.slug ||
                  this.sessionTitle ||
                  "";
              }

              if (payloadType === "message.part.updated") {
                const partType = part.type;
                const delta = properties.delta;

                if (
                  partType === "text" &&
                  delta !== undefined &&
                  delta !== null
                ) {
                  const lastAiMsg =
                    this.messageList[this.messageList.length - 1];
                  if (lastAiMsg && lastAiMsg.type === "ai") {
                    lastAiMsg.accumulatedText += String(delta);
                    if (properties.time?.end) {
                      lastAiMsg.loading = false;
                    }
                  }
                }

                if (partType === "step-finish") {
                  const lastAiMsg =
                    this.messageList[this.messageList.length - 1];
                  if (lastAiMsg && lastAiMsg.type === "ai") {
                    lastAiMsg.loading = false;
                  }
                  this.eventThinking = false;
                }
              }

              if (payloadType === "file.edited") {
                this.$nextTick(() => this.scanFiles());
              }
            } catch (e) {
              console.error("解析Event失败:", e);
            }
          };

          const read = () => {
            reader
              .read()
              .then(({ value, done }) => {
                if (done) {
                  this.eventAbortController = null;
                  this.$nextTick(() => this.subscribeEvent(conversationId));
                  return;
                }

                buffer += decoder.decode(value, { stream: true });
                let lineEnd = buffer.indexOf("\n");
                while (lineEnd !== -1) {
                  const line = buffer
                    .slice(0, lineEnd)
                    .replace(/\r$/, "")
                    .trimEnd();
                  buffer = buffer.slice(lineEnd + 1);
                  if (line.startsWith("data:")) {
                    const data = line.slice(5).trim();
                    if (data) processEventData(data);
                  }
                  lineEnd = buffer.indexOf("\n");
                }
                read();
              })
              .catch(() => {
                this.eventAbortController = null;
                this.$nextTick(() => this.subscribeEvent(conversationId));
              });
          };
          read();
        })
        .catch(() => {
          this.eventAbortController = null;
          this.$nextTick(() => this.subscribeEvent(conversationId));
        });
    },

    async scanFiles() {
      this.scanning = true;
      try {
        const response = await scanFilesApi(this.scanPath);
        if (response.code === 200 && response.data) {
          this.fileList = response.data.allFiles || [];
          this.fileListPage = 1;
          const newFiles = response.data.newFiles || [];
          this.newFilePaths = new Set(newFiles.map((f) => f.filePath));

          setTimeout(() => {
            this.newFilePaths.clear();
          }, 5000);
        }
      } catch (error) {
        console.error("扫描文件失败:", error);
        this.$message.error("扫描文件失败: " + (error.message || "未知错误"));
      } finally {
        this.scanning = false;
      }
    },
    // 获取文件类型
    getFileType(file) {
      const name = (file && (file.fileName || file.filePath)) || "";
      const ext = name.split(".").pop().toLowerCase();
      return ext;
    },
    // 添加已上传的文件(单个文件)
    addUploadedFiles(file) {
      //需要判断是否已存在  lastModified相同并且fileName相同则不添加
      const isExist = this.uploadedFiles.some(
        (f) =>
          f.lastModified === file.lastModified && f.fileName === file.fileName
      );
      if (isExist) {
        return;
      }
      this.uploadedFiles = [
        ...this.uploadedFiles,
        { ...file, fileType: this.getFileType(file) },
      ];
    },

    isNewFile(filePath) {
      return this.newFilePaths.has(filePath);
    },

    getFileIcon(file) {
      const name = (file && (file.fileName || file.filePath)) || "";
      const ext = name.split(".").pop().toLowerCase();
      const iconMap = {
        jpg: "el-icon-picture",
        jpeg: "el-icon-picture",
        png: "el-icon-picture",
        gif: "el-icon-picture",
        bmp: "el-icon-picture",
        webp: "el-icon-picture",
        svg: "el-icon-picture",
        ico: "el-icon-picture",
        mp4: "el-icon-video-camera",
        avi: "el-icon-video-camera",
        mov: "el-icon-video-camera",
        wmv: "el-icon-video-camera",
        flv: "el-icon-video-camera",
        mkv: "el-icon-video-camera",
        webm: "el-icon-video-camera",
        mp3: "el-icon-headset",
        wav: "el-icon-headset",
        flac: "el-icon-headset",
        ogg: "el-icon-headset",
        m4a: "el-icon-headset",
        zip: "el-icon-folder-opened",
        rar: "el-icon-folder-opened",
        "7z": "el-icon-folder-opened",
        tar: "el-icon-folder-opened",
        gz: "el-icon-folder-opened",
        pdf: "el-icon-document",
        doc: "el-icon-document",
        docx: "el-icon-document",
        xls: "el-icon-document",
        xlsx: "el-icon-document",
        ppt: "el-icon-document",
        pptx: "el-icon-document",
        txt: "el-icon-document",
        md: "el-icon-document",
        csv: "el-icon-document",
      };
      return iconMap[ext] || "el-icon-document";
    },

    formatFileSize(bytes) {
      if (!bytes || bytes === 0) return "0 B";
      const k = 1024;
      const sizes = ["B", "KB", "MB", "GB"];
      const i = Math.floor(Math.log(bytes) / Math.log(k));
      return Math.round((bytes / Math.pow(k, i)) * 100) / 100 + " " + sizes[i];
    },

    quoteFile(file) {
      if (!file || !file.fileName) return;
      // const name = file.fileName;
      // this.userMessage = this.userMessage
      //   ? this.userMessage.trimEnd() + " " + name
      //   : name;
      //  添加到输入框
      this.addUploadedFiles(file);
    },

    async downloadFile(file) {
      if (!file || !file.filePath) return;
      try {
        const res = await downloadScannedFileApi(file.filePath);
        if (blobValidate(res)) {
          this.$download.saveAs(
            res,
            file.fileName || file.filePath.split("/").pop()
          );
        } else {
          this.$message.error("下载失败");
        }
      } catch (e) {
        console.error("下载文件失败", e);
        this.$message.error("下载失败: " + (e.message || "未知错误"));
      }
    },

    triggerUploadInput() {
      if (this.eventThinking || this.uploading) return;
      this.$refs.uploadInput?.click();
    },

    onUploadInputChange(e) {
      const files = e.target.files;
      if (files && files.length) {
        this.uploadFiles(Array.from(files));
      }
      e.target.value = "";
    },

    async uploadFiles(files) {
      if (!files || !files.length) return;
      this.uploading = true;
      let successCount = 0;
      let failCount = 0;
      try {
        for (const file of files) {
          if (!file || !(file instanceof File)) continue;
          try {
            const res = await uploadScannedFileApi(file);
            if (res && res.code === 200) {
              successCount++;
            } else {
              failCount++;
            }
          } catch (err) {
            console.error("上传文件失败", file.name, err);
            failCount++;
          }
        }
        if (successCount > 0) {
          await this.scanFiles();
          this.$message.success(
            `成功上传 ${successCount} 个文件${
              failCount > 0 ? `，${failCount} 个失败` : ""
            }`
          );
        } else if (failCount > 0) {
          this.$message.error("上传失败");
        }
      } finally {
        this.uploading = false;
      }
    },

    formatTime(timestamp) {
      if (!timestamp) return "";
      const date = new Date(timestamp);
      const year = date.getFullYear();
      const month = String(date.getMonth() + 1).padStart(2, "0");
      const day = String(date.getDate() + 1).padStart(2, "0");
      const hours = String(date.getHours()).padStart(2, "0");
      const minutes = String(date.getMinutes()).padStart(2, "0");
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },

    handleChatSend(message) {
      this.userMessage = message;
      this.sendMessage();
    },

    handleModelChange(val) {
      this.ragCode = val;
    },

    handleThinkToggle(val) {
      console.log("深度思考状态:", val);
    },

    handleRemoveUploadedFile(index) {
      this.uploadedFiles.splice(index, 1);
    },

    handleFileDrop(e) {
      const files = e.dataTransfer?.files;
      if (files && files.length) {
        const newFiles = Array.from(files).map((file) => ({
          fileName: file.name,
          fileSize: file.size,
          fileType: file.type,
          file: file,
        }));
        this.uploadedFiles.push(...newFiles);
        this.uploadFiles(Array.from(files));
      }
    },

    handlePromptClick(tag) {
      const promptText = `[${tag.tagName}] `;
      this.userMessage = this.userMessage
        ? this.userMessage + promptText
        : promptText;
    },
  },
};
</script>

<style lang="scss" scoped>
.chat-page {
  height: calc(100vh - 84px);
  display: flex;
  flex-direction: column;

  .main-layout {
    display: flex;
    height: 100%;
    gap: 20px;
  }

  .left-panel {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-width: 0;
  }

  .right-panel {
    width: 350px;
    min-width: 300px;
    display: flex;
    flex-direction: column;
    border-left: 1px solid #e0e0e0;
    padding-left: 20px;
    background-color: #fafafa;
  }

  .file-list-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 15px 0;
    border-bottom: 1px solid #e0e0e0;
    margin-bottom: 10px;

    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }
    .file-list-header-actions {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }
    .file-list-header-actions .el-button + .el-button {
      margin-left: 4px;
    }
  }

  .file-list-container {
    flex: 1;
    overflow-y: auto;
    padding-right: 10px;

    .file-list-pagination {
      margin-top: 12px;
      padding: 8px 0;
      justify-content: center;
    }

    .empty-tip {
      text-align: center;
      color: #999;
      padding: 40px 20px;
      font-size: 14px;
    }
  }

  .file-list {
    .file-item {
      position: relative;
      background-color: #fff;
      border: 1px solid #e0e0e0;
      border-radius: 6px;
      padding: 12px;
      margin-bottom: 10px;
      transition: all 0.3s ease;
      cursor: pointer;

      &:hover {
        box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        transform: translateY(-1px);
      }

      &.new-file {
        background-color: #fff3cd;
        border-color: #ffc107;
        animation: highlight 0.5s ease;
      }

      .file-name {
        font-size: 14px;
        font-weight: 500;
        color: #333;
        margin-bottom: 6px;
        display: flex;
        align-items: center;

        i {
          margin-right: 6px;
          color: #409eff;
        }
      }

      .file-info {
        font-size: 12px;
        color: #999;

        .file-size {
          margin-right: 10px;
        }
      }

      .file-actions-overlay {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 12px;
        background: rgba(255, 255, 255, 0.92);
        border-radius: 6px;
        opacity: 0;
        pointer-events: none;
        transition: opacity 0.2s ease;
      }

      &:hover .file-actions-overlay {
        opacity: 1;
        pointer-events: auto;
      }
    }
  }

  @keyframes highlight {
    0% {
      background-color: #fff3cd;
    }
    50% {
      background-color: #ffe69c;
    }
    100% {
      background-color: #fff3cd;
    }
  }

  .session-title-bar {
    padding: 8px 12px;
    margin-bottom: 8px;
    font-size: 14px;
    font-weight: 600;
    color: #333;
    border-bottom: 1px solid #e8e8e8;
  }

  .chat-container {
    border-radius: 5px;
    padding: 20px 30px;
    margin-bottom: 20px;
    flex: 1;
    overflow-y: auto;
    min-height: 0;
  }

  ::v-deep .t-chat-box {
    width: 100%;
    margin: 10px;
  }

  .user-message-box {
    justify-content: flex-end;
    display: flex;
  }

  .user-message {
    background-color: #e3f2fd;
    padding: 10px 15px;
    border-radius: 5px;
    margin: 10px 0;
    min-width: auto;
    max-width: 60%;
  }

  .ai-message {
    background-color: #f8f9fa;
    padding: 10px;
    border-radius: 5px;
    margin: 10px 0;
    width: 80%;
  }

  .loading-inline {
    display: inline-flex;
    gap: 4px;
    margin-left: 8px;
  }

  .loading-dot {
    width: 6px;
    height: 6px;
    border-radius: 50%;
    background: #999;
    animation: dot 1.4s infinite ease-in-out both;
  }

  .loading-dot:nth-child(2) {
    animation-delay: 0.2s;
  }

  .loading-dot:nth-child(3) {
    animation-delay: 0.4s;
  }

  @keyframes dot {
    0%,
    80%,
    100% {
      transform: scale(0);
    }
    40% {
      transform: scale(1);
    }
  }

  .markdown-body {
    background-color: transparent !important;
  }

  .markdown-body table {
    display: table;
    width: 100%;
    margin: 8px 0;
    border-collapse: collapse;
    border-spacing: 0;
  }

  .markdown-body table tr {
    background-color: #ffffff;
    border-top: 1px solid #c6cbd1;
  }

  .markdown-body table tr:nth-child(2n) {
    background-color: #f6f8fa;
  }

  .markdown-body table th,
  .markdown-body table td {
    padding: 6px 13px;
    border: 1px solid #dfe2e5;
  }

  .markdown-body table th {
    font-weight: 600;
    background-color: #f6f8fa;
  }

  pre {
    background-color: #f6f8fa;
    padding: 16px;
    border-radius: 6px;
    overflow-x: auto;
  }

  code {
    font-family: "SFMono-Regular", Consolas, "Liberation Mono", Menlo, Courier,
      monospace;
    font-size: 85%;
    background-color: rgba(27, 31, 35, 0.05);
    padding: 0.2em 0.4em;
    border-radius: 3px;
  }

  .base-markdown-body::v-deep {
    font-size: 14px;
    background-color: #f7f9fb;
    padding-top: 10px;

    .loading {
      width: 22px;
      vertical-align: bottom;
    }

    .markdown-table {
      border: 1px solid #c6c6d0 !important;
      text-align: left;
      border-spacing: 0px;

      .table-header {
        padding: 12px 16px;
        background-color: #e5e7ed;
        border-left: 1px solid #c6c6d0;
      }

      .table-cell {
        background-color: inherit !important;
        border-top: 1px solid #c6c6d0;
        border-left: 1px solid #c6c6d0;
        padding: 10px 16px;
      }
    }

    .language-code {
      width: 100%;
      background-color: #f8f8f8;
    }

    .echarts-container {
      width: 100%;
      height: 300px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
  }
}
</style>
