# OpenFeign + Seata 分布式事务极简使用教程（微服务必看）

我给你写**最简单、能直接落地、不绕弯**的版本，你复制就能用，专门解决：

**OpenFeign 远程调用 → 一方失败 → 全部回滚（事务同步）**

---

## 一、核心一句话

在**发起调用的服务**上加 `@GlobalTransactional`

Seata 会自动管理所有通过 OpenFeign 调用的微服务事务

**一个失败，全部回滚**

---

## 二、3步集成（所有微服务都要做）

### 1. 每个微服务加依赖（pom.xml）

```XML

<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-seata</artifactId>
</dependency>
```

### 2. 每个微服务加配置（application.yml）

```YAML

seata:
  enabled: true
  application-id: ${spring.application.name}
  tx-service-group: my_test_group # 自定义分组，所有服务保持一致
  service:
    vgroup-mapping:
      my_test_group: default # 映射到Seata集群名
    grouplist:
      default: 127.0.0.1:8091 # Seata 服务地址
```

### 3. 启动 Seata Server（单独启动）

- 下载 Seata

- 双击启动 `seata-server.bat` 或 `sh seata-server.sh`

- 默认端口：**8091**

---

## 三、OpenFeign 中使用（最关键）

### 发起方服务（调用方）

```Java

@Service
public class OrderService {

    @Autowired
    private StockFeign stockFeign;

    // 核心注解：开启分布式事务
    @GlobalTransactional(rollbackFor = Exception.class)
    public void createOrder() {
        // 1. 本地数据库操作
        orderMapper.insert(order);
        
        // 2. OpenFeign 远程调用
        stockFeign.deductStock();
        
        // 任意一步报错 → 全部回滚
    }
}
```

### 被调用方服务（无需加注解）

```Java

@Service
public class StockService {
    public void deductStock() {
        // 数据库操作
        stockMapper.update();
    }
}
```

---

## 四、效果（自动实现）

- 订单服务插入成功

- 库存服务远程调用**失败**

- **Seata 自动回滚订单**

- 两个服务数据保持一致，不会出现“订单创建了但库存没扣”

---

## 五、你必须知道的极简规则

1. **只在调用入口加 ** **`@GlobalTransactional`**

2. 被调用服务**什么都不用加**

3. OpenFeign 正常写，不用改造

4. 所有参与的微服务**都要引入 Seata 依赖**

5. 只要抛异常，就自动全回滚

---

## 六、最常见问题（我直接告诉你答案）

### Q：为什么调用失败了，没回滚？

A：

1. 没加 `@GlobalTransactional`

2. 被调用方没引 Seata

3. Seata 没启动

4. 配置里 tx-service-group 不一致

### Q：OpenFeign 调用超时怎么办？

A：Seata 会自动判定失败 → 回滚。

---

需要我给你：

**直接可复制的 OpenFeign + Seata 完整模板代码（含启动类+yml）** 吗？
> （注：文档部分内容可能由 AI 生成）