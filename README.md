# 智能剃须刀 IoT 小程序后端（smart-shaver）

基于 Spring Boot 2.7 + MyBatis-Plus + MySQL 8 的智能剃须刀 IoT 设备管理小程序后端，参考 `elebike` 项目架构。提供设备绑定/解绑/查询/上报、设备录音管理、用户动画/图片素材管理，以及微信登录（含 dev mock 模式）。

## 技术栈

| 层 | 技术 | 版本 |
| --- | --- | --- |
| 语言 | Java | 11 |
| 框架 | Spring Boot | 2.7.18 |
| ORM | MyBatis-Plus | 3.4.3.1 |
| 数据库 | MySQL | 8.0 |
| 鉴权 | Spring Security 5.7 + JJWT 0.11.5 |
| 文档 | springdoc-openapi-ui | 1.6.14 |
| 文件存储 | 本地磁盘 + 静态资源映射 |

## 目录结构

```
smart-shaver/
├── pom.xml
├── device-api.md               # 完整接口文档
├── sql/init.sql                # 4 张表建表脚本
└── src/main/
    ├── java/org/lanjing/shaveriot/smartshaver/
    │   ├── SmartShaverApplication.java
    │   ├── config/             # SecurityConfig / WebMvcConfig / JwtService / JwtInterceptor / GlobalExceptionHandler / SwaggerConfig / AppConfig
    │   ├── controller/         # UserController / DeviceController / RecordController / AssetController
    │   ├── service/            # UserService / DeviceService / RecordService / AssetService / FileStorageService + impl
    │   ├── mapper/             # UserMapper / DeviceMapper / RecordingMapper / UserAssetMapper
    │   ├── entity/             # User / Device / Recording / UserAsset
    │   ├── dto/                # 请求/响应对象
    │   └── util/               # ApiResponse / BusinessException / ErrorInfo
    └── resources/
        ├── application.yml
        ├── application-dev.yml
        ├── logback-spring.xml
        └── mapper/             # UserMapper.xml
```

## 快速开始

### 1. 启动 MySQL（Docker）

```bash
docker compose up -d
```

容器会自动挂载 `sql/init.sql` 完成建库建表。数据库 `smartshaver`，root 密码 `123456`，端口 `3307`。

> 若本地已安装 MySQL，也可直接执行 `sql/init.sql`，并修改 `application-dev.yml` 中的数据源。

### 2. 启动后端

> **JDK 要求**：本项目目标运行时为 **JDK 11**（与 elebike 对齐，`pom.xml` 中 `java.version=11`）。
> MyBatis-Plus 3.4.x 的 lambda 查询依赖反射访问 `SerializedLambda`，在 JDK 16+ 上会被模块系统拦截。
> 因此请用 JDK 11 构建/运行。若必须在 JDK 16+ 上运行，启动时需加 JVM 参数：
> `java --add-opens java.base/java.lang.invoke=ALL-UNNAMED --add-opens java.base/java.lang.reflect=ALL-UNNAMED -jar target/smart-shaver.jar`

```bash
mvn spring-boot:run
# 或打包后运行（确保 JAVA_HOME 指向 JDK 11）
mvn clean package -DskipTests
java -jar target/smart-shaver.jar
```

启动后访问：
- 应用：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html

### 3. 登录（dev mock 模式）

`application.yml` 中 `wechat.appid` / `wechat.secret` 默认为空，进入 dev mock 模式：直接把 `code` 当作 openid 发放 token。

```bash
curl -X POST http://localhost:8080/api/user/login \
  -H 'Content-Type: application/json' \
  -d '{"code":"oTEST001","nickname":"测试"}'
```

返回：

```json
{"code":"200","message":"success","data":{"token":"eyJ...","openid":"oTEST001","name":"测试"}}
```

后续接口请求头携带：

```
Authorization: <token>
```

### 4. 微信正式模式

设置环境变量后重启：

```bash
export WECHAT_APPID=wx你的appid
export WECHAT_SECRET=你的secret
```

`/api/user/login` 将走真实 `jscode2session` 流程。

## 接口一览

| 接口 | 说明 |
| --- | --- |
| POST `/api/user/login` | 微信登录（dev mock / 正式） |
| GET `/api/user/info` | 当前用户信息 |
| POST `/api/user/change_name` | 修改用户名 |
| POST `/api/device/bind` | 绑定设备 |
| POST `/api/device/unbind` | 解绑设备 |
| GET `/api/device/list` | 设备列表（含录音） |
| GET `/api/device/detail` | 设备详情 |
| POST `/api/device/update` | 上报/更新设备信息 |
| POST `/api/record/upload` | 上传录音（multipart） |
| POST `/api/record/delete` | 删除录音 |
| GET `/api/image/list` | 素材列表 |
| POST `/api/image/upload` | 新增素材（multipart） |
| POST `/api/image/replace` | 替换素材（multipart） |
| POST `/api/image/delete` | 删除素材 |

完整请求/响应格式见 [`device-api.md`](./device-api.md)。

## 核心业务规则

- **设备数量**：单用户最多 6 台设备（`shaver.device.max-per-user`）。
- **录音**：一台设备最多一条录音，重复上传覆盖旧的（含磁盘文件）。DB 通过 `recording.device_id` 唯一约束保证。
- **素材**：与设备无关，按用户隔离；每个 tab（animation / image）最多 4 个（`shaver.asset.max-per-tab`）。
- **文件大小**：录音 ≤ 10MB；图片/动画 ≤ 5MB。
- **文件访问**：接口返回相对路径 `/uploads/...`，通过静态映射直接访问。

## 关键约定

- **鉴权**：`Authorization: <token>`，**裸 token**（不带 `Bearer ` 前缀），由 `JwtInterceptor` 校验并设置 `openid` 请求属性。
- **响应格式**：统一 `{code, message, data}`，HTTP 恒 200，业务错误由 `code` 区分。

## 脚本

```bash
doc/start.sh   # 打包并在后台启动（本地开发）
doc/stop.sh    # 停止后台进程
doc/tunnel.sh  # 启动 cpolar 内网穿透（只穿透，不启后端）
doc/deploy.sh  # 一键部署到服务器 Docker（见下）
```

## 部署到服务器（Docker）

将后端部署到服务器的 Docker，复用服务器已有的 MySQL，暴露端口 `6666`。

### 架构

```
本机 mvn 打包(jar) ──rsync──> 服务器 ~/smart-shaver ──docker build──> 容器 :6666
                                                            │
                                            连接服务器已有 MySQL（host.docker.internal）
```

部署文件：
- `Dockerfile`：基于 `eclipse-temurin:11-jre`，运行预打包 jar，prd profile。
- `docker-compose.deploy.yml`：端口 `6666:8080`，上传/日志目录持久化，环境变量注入配置。
- `src/main/resources/application-prd.yml`：生产配置，MySQL/JWT/微信凭证全部走环境变量。
- `doc/deploy.sh`：一键部署脚本。

### 前置条件

1. 本机与服务器已配好 SSH 免密（一次性）：
   ```bash
   ssh-copy-id -i ~/.ssh/id_ed25519.pub ccdnas@192.168.10.30
   ```
2. 服务器已装 Docker，且 `ccdnas` 用户在 `docker` 组里（免 sudo 跑 docker）。
3. 服务器已有可用的 MySQL（脚本会自动探测端口，并引导配置库名/账号/密码）。

### 一键部署

```bash
./doc/deploy.sh             # 部署（首次会引导配置 MySQL 信息，写入服务器 .env.deploy）
./doc/deploy.sh --rebuild   # 强制重新构建镜像（改了 Dockerfile/依赖后用）
```

### 运维命令

```bash
./doc/deploy.sh logs        # 实时日志
./doc/deploy.sh status      # 容器状态
./doc/deploy.sh restart     # 重启
./doc/deploy.sh stop        # 停止并移除容器
```

### 访问

部署成功后：`http://192.168.10.30:6666`

环境变量覆盖（在服务器 `~/smart-shaver/.env.deploy` 修改后 `./doc/deploy.sh restart`）：

| 变量 | 说明 |
| --- | --- |
| `MYSQL_HOST/PORT/DATABASE/USER/PASSWORD` | MySQL 连接 |
| `JWT_SECRET` | JWT 签名密钥（生产建议修改） |
| `WECHAT_APPID/SECRET` | 留空=mock 登录模式；填了走真实微信 |

> 修改 `.env.deploy` 后需 `./doc/deploy.sh restart` 生效。上传的文件持久化在服务器 `~/smart-shaver/uploads/`。

