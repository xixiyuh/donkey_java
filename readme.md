# Donkey Behavior Platform · MySQL Pro

驴 mating 行为检测的**后端业务平台 + Web 控制台 Demo**。

- 边缘/算法端：YOLO + 对比分类，检测到疑似 mating 后，把一条 JSON 事件 POST 给后端。
- 后端：Spring Boot 3（WebFlux + JPA + Redis），负责**幂等接入、规则过滤、窗口统计、时空去重、事件入库与截图 URL 存储**。
- 前端：React + Vite，负责**设备选择、规则配置、原始/有效事件分页查看、截图预览与 Demo 事件发送**。

> 一句话：把边缘算法的检测结果“托管”进来，做强幂等接入、可配置规则过滤、窗口统计与去重、图像证据归档，形成可运营的业务闭环。

------

## 1. 技术栈

### 后端

- **Java 17**
- **Spring Boot 3.3.x**
  - `spring-boot-starter-webflux`（响应式 REST API）
  - `spring-boot-starter-data-jpa`（JPA + Hibernate）
  - `spring-boot-starter-data-redis`（窗口统计 & 去重）
  - `spring-boot-starter-actuator`（健康检查、指标暴露）
- **MySQL 8**
  - `mating_events_raw` / `mating_events_effective` / `rules`
  - 强幂等唯一索引：`mating_events_raw(device_id, frame_index)`
- **Redis**
  - `ZSet`：10s / 60s 窗口统计和位置方差
  - `Hash`：最近一次有效事件（时间 + 位置）做时空去重
- **本地文件存储**
  - 上传截图存到 `./uploads` 目录，对外暴露 `http://localhost:8081/uploads/**` 直链

### 前端

- **Node.js 18+ / npm**
- **Vite + React**
- 自定义组件：
  - `DeviceInput`：设备 ID 选择与载入
  - `RulePanel`：规则查看与修改
  - `EventTable`：原始/有效事件列表 + 截图预览
  - `DemoSender`：发送 Demo 事件（可选截图）

------

## 2. 目录结构（示意）

后端大致结构：

```
donkey-behavior-platform/
  ├── pom.xml
  ├── src/main/java/com/example/donkey/
  │   ├── DonkeyBehaviorPlatformApplication.java  # 启动类
  │   ├── domain/entity/
  │   │   ├── Rule.java
  │   │   ├── MatingEventRaw.java
  │   │   └── MatingEventEffective.java
  │   ├── domain/repo/
  │   │   ├── RuleRepository.java
  │   │   ├── MatingEventRawRepository.java
  │   │   └── MatingEventEffectiveRepository.java
  │   ├── service/
  │   │   ├── IngestService.java    # 幂等 + 过滤 + 窗口 + 去重 + 生效
  │   │   └── AssetService.java     # 截图本地上传
  │   ├── Controller/
  │   │   ├── IngestController.java   # /api/v1/ingest/mating-events
  │   │   ├── EventController.java    # /api/v1/events/**
  │   │   ├── RuleController.java     # /api/v1/rules/**
  │   │   ├── DeviceController.java   # /api/v1/devices
  │   │   └── AssetController.java    # /api/v1/assets/upload
  │   └── config/（如有：Redis 配置等）
  └── src/main/resources/
      ├── application.yml
      └── schema.sql / data.sql（如需要）
```

前端大致结构（`donkey-frontend/`）：

```
donkey-frontend/
  ├── index.html
  ├── package.json
  └── src/
      ├── main.jsx
      ├── App.jsx
      ├── api.js          # 封装调用后端 API
      ├── styles.css
      └── components/
          ├── DeviceInput.jsx
          ├── RulePanel.jsx
          ├── EventTable.jsx
          └── DemoSender.jsx
```

------

## 3. 环境准备（无 Docker 路线）

以 Windows 为例。

### 3.1 必要软件

- JDK 17
- Maven 3.x
- Node.js 18+（自带 npm）
- MySQL 8
- Redis（本地或远程）

你当前的本地环境：

- **MySQL**
  - host: `localhost`
  - port: `3306`
  - user: `root`
  - password: `root`
- **Redis**
  - host: `123.56.93.229`
  - port: `6379`
  - password: `123321`

### 3.2 创建数据库

在 MySQL 中执行：

```
CREATE DATABASE IF NOT EXISTS donkeydb
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### 3.3 后端配置示例（`src/main/resources/application.yml`）

```
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/donkeydb?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8
    username: root
    password: root
  jpa:
    hibernate:
      ddl-auto: none
    show-sql: true
    properties:
      hibernate.format_sql: true

  data:
    redis:
      host: 123.56.93.229
      port: 6379
      password: 123321

  webflux:
    static-path-pattern: /uploads/**
  web:
    resources:
      static-locations: file:./uploads/

# 本地文件上传相关配置
donkey:
  assets:
    upload-dir: uploads
    public-prefix: http://localhost:8081/uploads
```

------

## 4. 启动步骤

### 4.1 启动后端

在后端项目根目录执行：

```
# 1. 打包
mvn clean package -DskipTests

# 2. 启动（或者直接用 IDEA 运行主类）
java -jar target/donkey-behavior-platform-0.0.1-SNAPSHOT.jar
```

> 确保 MySQL 和 Redis 已经启动，否则后端会报连接错误。

------

### 4.2 启动前端

在前端项目（`donkey-frontend/`）目录：

```
npm install
npm run dev -- --host
```

默认会在 `http://localhost:5173` 启一个 dev server。

------

## 5. 核心业务流程 & 数据流向

### 5.1 边缘算法上报 JSON

设备侧（YOLO + 对比分类）检测到疑似 mating，组装一条 JSON：

```
{
  "deviceId": "rk3588-demo",
  "videoId": "cam1",
  "frameIndex": 1234567,
  "ts": "2025-11-16T05:21:37Z",
  "yoloConf": 0.86,
  "contrastiveProb": 0.78,
  "bbox": { "x1": 420, "y1": 380, "x2": 650, "y2": 560 },
  "center": { "x": 535, "y": 470 },
  "imgSize": { "w": 1920, "h": 1080 },
  "model": { "yolo": "0710", "contrastive": "ep21", "version": "v1" },
  "screenshotUrl": "http://localhost:8081/uploads/xxx.jpg"   // 可选
}
```

通过：

```
POST /api/v1/ingest/mating-events
Content-Type: application/json
```

发给后端。

------

### 5.2 入库幂等：`mating_events_raw`

- 表结构关键信息：

```
CREATE TABLE mating_events_raw (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id VARCHAR(64) NOT NULL,
  frame_index BIGINT NOT NULL,
  ...
  UNIQUE KEY uq_raw_device_frame (device_id, frame_index)
);
```

- 后端逻辑（IngestService）：
  1. 基于当前 JSON 创建 `MatingEventRaw` 实体；
  2. 通过 `saveAndFlush` 落库；
  3. 如果遇到唯一索引冲突（`Duplicate entry ... for key 'uq_raw_device_frame'`），认为是**重复上报**，计一个 duplicate 指标，直接返回，不再继续后续逻辑。

> 这样可以适配“至少一次传输”的网络策略，同时保证库里不会出现重复事件。

------

### 5.3 规则 & 窗口 & 去重 & 生效

上报成功后，对这条 raw 事件按设备级规则做决策：

1. **加载规则**：`RuleRepository.findByDeviceId(deviceId)`
2. **基础过滤**：
   - 是否在“上半区”：`center_y / img_h < upper_ratio`
   - 最小面积：`(x2 - x1) * (y2 - y1) >= min_area`
   - 宽高比阈值：`min_aspect_ratio <= w/h <= max_aspect_ratio`
3. **窗口统计（Redis ZSet）**：
   - key 例如：`window:10s:{deviceId}`、`window:60s:{deviceId}`
   - member：可以是 `frameIndex` 或 `rawEventId`
   - score：时间戳
   - 使用 `ZADD` / `ZREMRANGEBYSCORE` / `ZCARD` 做 10 秒 / 60 秒内的计数；
   - 根据 `min_count_10s` / `min_count_60s` 决定是否通过窗口规则。
4. **位置方差**：
   - 把窗口内的 center_x / center_y 也存入 Redis；
   - 简单计算 x/y 的方差，过滤“乱晃”噪声。
5. **时空去重（Redis Hash）**：
   - key：`dedup:last:{deviceId}`
   - value：`{ts, cx, cy}`
   - 当前事件与最近一次有效事件做“时间差 + 像素距离”判断：
     - 若 `Δt < dedup_time_sec` 且 `dist(center, lastCenter) < dedup_distance_px`，认为过近，跳过。
6. **生效事件落库：`mating_events_effective`**
   - 字段：
     - `raw_event_id`：关联原始事件
     - `device_id`
     - `ts`
     - `reason`：例如 `"PASS_ALL"`
     - `screenshot_url`
   - 通过 `MatingEventEffectiveRepository.save()` 持久化。

> 最终：
>
> - **mating_events_raw**：保留所有（去重前）“疑似”事件，带模型信息和截图 URL；
> - **mating_events_effective**：只保留通过所有规则的“真正生效”的行为事件。

------

## 6. API 速览

### 6.1 事件接入

- **POST** `/api/v1/ingest/mating-events`
   请求体为上述 JSON。

### 6.2 事件查询

- 原始事件：
  - **GET** `/api/v1/events/raw?deviceId=...&page=0&size=20`
- 有效事件：
  - **GET** `/api/v1/events/effective?deviceId=...&page=0&size=20`
- 删除有效事件：
  - **DELETE** `/api/v1/events/effective/{id}`

### 6.3 规则管理

- 获取某设备规则：
  - **GET** `/api/v1/rules/{deviceId}`
- 创建/覆盖规则：
  - **POST** `/api/v1/rules`
- 删除规则：
  - **DELETE** `/api/v1/rules/{deviceId}`

> 前端 `RulePanel` 里有一个“创建默认规则”按钮，会给当前设备创建一条默认规则。

### 6.4 设备列表

- **GET** `/api/v1/devices`
   从已有事件中聚合出所有 `device_id`。

### 6.5 截图上传（本地文件版）

- **POST** `/api/v1/assets/upload`
   `multipart/form-data`，字段名 `file`。
   返回：纯文本的 URL，例如：

```
http://localhost:8081/uploads/0b7a8a07-5c1a-4e66-b4f3-fd6c2a6d11ab.jpg
```

前端写入 `screenshotUrl` 字段，表格 `<img src={row.screenshotUrl} />` 即可预览。

### 6.6 健康与指标

- **GET** `/actuator/health`
- **GET** `/actuator/prometheus`（可配置 Prometheus 转 scrape）

------

## 7. 前端页面说明

访问：`http://localhost:5173`

### 7.1 顶部

- 项目标题
- 简要描述

### 7.2 左侧

1. **设备输入 + 载入按钮（DeviceInput）**
   - 输入设备 ID（默认 `rk3588-demo`）
   - 点击“载入设备”，会刷新当前设备的原始/有效事件列表。
2. **Tab 切换**
   - “有效事件”：展示 `mating_events_effective`
   - “原始事件”：展示 `mating_events_raw`
3. **事件表格（EventTable）**
   - 分页展示事件 ID、时间戳、截图预览（如果有 URL）、模型信息等。
   - 有效事件支持删除。
4. **Demo 事件发送（DemoSender）**
   - 可选上传一张本地截图；
   - 点击发送 Demo 事件，前端会：
     1. （如果有文件）调用 `/assets/upload` 获取截图 URL；
     2. 组装一条 JSON 事件；
     3. POST 到 `/ingest/mating-events`；
     4. 弹框提示成功/失败，并可手动刷新事件列表查看效果。

### 7.3 右侧

- **RulePanel**
  - 显示当前设备的规则配置；
  - 支持修改并保存（调用后端规则 API）；
  - 提供“创建默认规则”按钮。

------

## 8. 常见问题 & 排错

1. **后端启动报：Access denied for user 'root'@'localhost'**
   - 检查 `application.yml` 中的 `spring.datasource.username/password` 是否与你本机 MySQL 一致。
   - 检查数据库 `donkeydb` 是否已创建。
2. **前端“Failed to fetch”**
   - 后端没启动；
   - 端口不一致（后端默认 8081，前端 API_BASE 要指向 `http://localhost:8081/api/v1`）；
   - 浏览器跨域配置问题（开发环境下一般 ok，Vite 直调端口）。
3. **上传截图报错**
   - 检查 `uploads` 目录是否存在 / 有写入权限；
   - 检查 `application.yml` 中 `donkey.assets.upload-dir` 与 `static-locations` 是否一致。
4. **发送 Demo 事件 500：规则未配置**
   - 保证当前设备下，先在右侧 `RulePanel` 里点击“创建默认规则”；
   - 或者后端 IngestService 已启用“自动创建默认规则”的开关。