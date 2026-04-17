# 用户列表分页优化计划 - 批量获取头像预览URL

## 背景问题
当前 `UserServiceImpl.pageUsers()` 中，虽然批量查询了文件信息（`getFilesByIds`），但在循环中仍逐个调用 `getPreviewUrl()` 获取头像预览URL，导致 N+1 问题。

## 优化目标
后端在分页查询时一次性批量获取所有头像URL，在内存中组装好返回给前端，减少不必要的远程调用。

## 实施步骤

### 1. file-service 添加批量获取预览URL接口
- **文件**: `MinioController.java`
- **新增接口**:
  - 路径: `POST /minio/preview/batch`
  - 接收: `List<Long> fileIds`
  - 返回: `Result<Map<Long, String>>` (fileId -> 预览URL 的映射)

### 2. auth-service 添加对应的 Feign 方法
- **文件**: `FileServiceClient.java`
- **新增方法**:
  - `getPreviewUrls(@RequestBody List<Long> fileIds) : Result<Map<Long, String>>`

### 3. 修改 UserServiceImpl.pageUsers() 逻辑
- **文件**: `UserServiceImpl.java`
- **修改内容**:
  - 用一次 `getPreviewUrls()` 调用替代循环调用 `getPreviewUrl()`
  - 在内存中组装 avatarUrl 到 UserDetailVO

## 涉及文件清单
1. `sys-backend/file-service/src/main/java/org/example/controller/MinioController.java`
2. `sys-backend/auth-service/src/main/java/org/example/feign/FileServiceClient.java`
3. `sys-backend/auth-service/src/main/java/org/example/service/impl/UserServiceImpl.java`
