# file-service 开发计划

## [x] Task 1: 配置 pom.xml 依赖
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 添加 file-service 模块的所有必要依赖
  - 包括：Spring Boot Web、Validation、Data Redis、MyBatis-Plus、MySQL、Lombok、Hutool、Nacos、OpenFeign、MinIO、Thumbnailator 等
- **Success Criteria**:
  - pom.xml 包含所有必要的依赖
  - 依赖版本与父 pom.xml 保持一致
- **Test Requirements**:
  - `programmatic` TR-1.1: 检查 pom.xml 包含所有列出的依赖
  - `human-judgement` TR-1.2: 检查依赖结构清晰，注释完整

---

## [x] Task 2: 创建 File 实体类和枚举类
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 在 common-module 中创建 File 实体类
  - 创建存储类型枚举（StorageTypeEnum）
  - 创建文件状态枚举（FileStatusEnum）
  - 实体类与数据库表结构对应
- **Success Criteria**:
  - File 实体类包含所有数据库字段
  - 使用 MyBatis-Plus 注解（@TableName、@TableId、@TableLogic）
  - 枚举类定义清晰
- **Test Requirements**:
  - `programmatic` TR-2.1: 验证实体类字段与数据库表一致
  - `human-judgement` TR-2.2: 检查注解使用正确，代码规范

---

## [x] Task 3: 创建配置文件 application.yml
- **Priority**: P0
- **Depends On**: None
- **Description**: 
  - 配置文件服务端口（8083）
  - 配置 Nacos 服务发现和配置中心
  - 配置本地上传路径
  - 配置 MinIO 连接信息
  - 配置 Redis
- **Success Criteria**:
  - application.yml 配置完整
  - Nacos 配置正确
  - 本地存储和 MinIO 配置齐全
- **Test Requirements**:
  - `programmatic` TR-3.1: 检查配置文件包含所有必要配置项
  - `human-judgement` TR-3.2: 检查配置结构清晰，注释完整

---

## [x] Task 4: 创建配置类
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建 StorageProperties 配置属性类
  - 创建 MinioConfig 配置类
- **Success Criteria**:
  - 配置类能够正确读取 application.yml 配置
  - MinIO 客户端 Bean 正确配置
- **Test Requirements**:
  - `programmatic` TR-4.1: 验证配置属性类字段完整
  - `human-judgement` TR-4.2: 检查配置类代码规范，注释完整

---

## [x] Task 5: 创建工具类
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建 Md5Util - MD5 计算工具类
  - 创建 FileUtil - 文件处理工具类
  - 创建 ImageUtil - 图片缩略图工具类
- **Success Criteria**:
  - MD5 工具能正确计算文件 MD5
  - 文件工具能处理文件扩展名、MIME 类型
  - 图片工具能生成缩略图
- **Test Requirements**:
  - `programmatic` TR-5.1: 验证工具类方法完整
  - `human-judgement` TR-5.2: 检查工具类代码规范，注释完整

---

## [x] Task 6: 创建 Mapper 和 Service 层
- **Priority**: P0
- **Depends On**: Task 2
- **Description**: 
  - 创建 FileMapper 接口
  - 创建 FileService 接口
  - 创建 FileServiceImpl 实现类
  - 实现 MD5 去重逻辑
  - 实现软删除逻辑
- **Success Criteria**:
  - Mapper 继承 BaseMapper<File>
  - Service 包含基本 CRUD 方法
  - MD5 去重功能实现
- **Test Requirements**:
  - `programmatic` TR-6.1: 验证 Mapper 和 Service 接口完整
  - `human-judgement` TR-6.2: 检查 Service 实现逻辑正确

---

## [x] Task 7: 创建存储服务
- **Priority**: P0
- **Depends On**: Task 4, Task 5
- **Description**: 
  - 创建 LocalStorageService - 本地存储服务
  - 创建 MinioStorageService - MinIO 存储服务
  - 实现文件上传、删除、下载功能
- **Success Criteria**:
  - 本地存储能正确保存和删除文件
  - MinIO 存储能正确上传、删除和下载文件
- **Test Requirements**:
  - `programmatic` TR-7.1: 验证存储服务方法完整
  - `human-judgement` TR-7.2: 检查存储服务实现逻辑正确

---

## [x] Task 8: 创建 Controller 层
- **Priority**: P0
- **Depends On**: Task 6, Task 7
- **Description**: 
  - 完善 FileController - 本地存储接口
  - 完善 MinioController - MinIO 存储接口
  - 实现上传、删除、查询接口
  - 支持 business_type + business_id 参数
- **Success Criteria**:
  - 所有 RESTful 接口正确实现
  - 请求方式正确（POST/DELETE/GET）
  - 支持业务关联字段
- **Test Requirements**:
  - `programmatic` TR-8.1: 验证所有接口端点存在
  - `human-judgement` TR-8.2: 检查接口设计符合 RESTful 规范

---

## [x] Task 9: 创建启动类 FileServiceApp
- **Priority**: P0
- **Depends On**: Task 1
- **Description**: 
  - 创建 Spring Boot 启动类
  - 添加 @EnableDiscoveryClient 注解
  - 添加 @EnableFeignClients 注解
- **Success Criteria**:
  - 启动类正确配置
  - 包含所有必要的注解
- **Test Requirements**:
  - `programmatic` TR-9.1: 验证启动类存在且注解正确
  - `human-judgement` TR-9.2: 检查启动类代码规范

---

## [x] Task 10: 验证并测试
- **Priority**: P1
- **Depends On**: Task 1-9
- **Description**: 
  - 检查所有文件是否创建完整
  - 验证代码结构正确
  - 确保所有功能模块齐全
- **Success Criteria**:
  - 所有计划的文件都已创建
  - 代码结构清晰
  - 功能模块完整
- **Test Requirements**:
  - `programmatic` TR-10.1: 验证所有文件存在
  - `human-judgement` TR-10.2: 检查整体代码质量
