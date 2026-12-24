# Ordering-system

微信小程序点餐系统 + Spring Boot 后端：覆盖微信登录、首页轮播、菜品分类、购物车、满减下单、订单列表与详情、备注、模拟支付、库存扣减和消费记录。

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6db33f?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0%2B-4479a1?logo=mysql&logoColor=white)
![WeChat Mini Program](https://img.shields.io/badge/WeChat-Mini%20Program-07c160?logo=wechat&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-green)

> 支付为学习演示用的**模拟支付**，不接入真实微信支付；默认配置仅适合本地开发与微信开发者工具模拟器。

## 功能

- **微信登录**：`wx.login` 获取 code，后端调用 `jscode2session` 换 openid，通过 `JSESSIONID` 保持会话。
- **首页与菜单**：首页轮播图、广告图、分类图；按分类展示有库存的在售菜品和满减活动。
- **购物车与下单**：前端维护购物车，服务端校验菜品、数量、价格、库存并计算满减后的实付金额。
- **订单闭环**：创建订单、订单列表游标分页、订单详情、订单备注、模拟支付、消费记录。
- **库存与幂等**：创建订单时校验库存，支付成功时才在同一事务内原子扣减；同一订单重复支付不会重复扣库存或累计消费。
- **用户隔离**：订单只允许本人查看、备注和支付；未登录返回 401，访问他人订单返回 404。

## 架构

```mermaid
flowchart LR
    MP[微信小程序<br/>WXML / WXSS / JS] -->|HTTP JSON + JSESSIONID| API[Spring Boot 4 / Java 17]
    API --> WEB[FoodController / UserController]
    WEB --> SVC[FoodServiceImpl / UserServiceImpl]
    SVC --> MAP[MyBatis-Plus Mapper]
    MAP --> DB[(MySQL · weixin)]
    API --> STATIC[classpath:/static/uploads]
    SVC -. jscode2session .-> WX[微信开放接口]
```

## 技术栈

| 部分 | 技术 |
|---|---|
| 小程序 | 微信小程序原生框架、WXML、WXSS、JavaScript |
| 后端 | Java 17、Spring Boot 4.1.0、MyBatis-Plus 3.5.15 |
| 数据库 | MySQL 8.0+，业务库 `weixin` |
| 构建 | Maven Wrapper（`mvnw` / `mvnw.cmd`） |
| 质量与协作 | GitHub Actions、Dependabot、Issue 表单、PR 模板、MIT License |

## 目录结构

```text
.
├─ .github/                         # CI、Dependabot、Issue 表单、PR 模板
├─ miniprogram/                     # 微信小程序前端
│  ├─ pages/                        # 首页、菜单、订单、消费记录
│  ├─ components/                   # 自定义导航栏
│  ├─ images/                       # 小程序本地图标
│  ├─ utils/                        # 请求封装、Cookie、购物车动画、baseUrl 配置
│  ├─ app.js / app.json / app.wxss
│  └─ project.config.json
├─ backend/                         # Spring Boot 后端
│  ├─ src/main/java/com/example/order/
│  ├─ src/main/resources/
│  │  ├─ application.properties
│  │  ├─ application-local.properties.example
│  │  └─ static/                    # 菜品图片和首页默认图片
│  ├─ src/test/
│  ├─ pom.xml / mvnw / mvnw.cmd
│  └─ README.md                     # 接口与业务规则详情
├─ database/
│  └─ weixin_init.sql               # 脱敏后的数据库初始化脚本
├─ .editorconfig
├─ .gitignore
├─ CONTRIBUTING.md / SECURITY.md / CHANGELOG.md / LICENSE
└─ README.md
```

> `backend/target/`、`dist/`、`.idea/` 等均为本地构建/打包产物，不属于源码，已被 `.gitignore` 忽略。

## 快速开始

### 1. 准备环境

- JDK 17
- MySQL 8.0+
- IntelliJ IDEA（或能运行 Java 的命令行）
- 微信开发者工具

### 2. 准备数据库

仓库提供脱敏初始化脚本 [database/weixin_init.sql](database/weixin_init.sql)，在 MySQL 8.0+ 中运行即可创建 `weixin` 库及 8 张表并写入基础数据：

- 保留 9 个分类、81 个菜品和图片/满减配置；
- 所有菜品库存 `remaining` 初始化为 10；
- `user`、`order1`、`order_food`、`admin`、`chat_message` 初始为空；
- `setting.appsecret` 为占位符 `YOUR_WECHAT_APPSECRET`，不包含真实 AppSecret 或数据库密码（AppID 为小程序公开标识）。

在仓库根目录的 Windows 命令提示符中执行（MySQL 客户端需在 PATH 中）：

```cmd
mysql -uroot -p --default-character-set=utf8mb4 < database\weixin_init.sql
```

也可以在 Navicat、MySQL Workbench 中打开该 SQL 文件直接运行；`mysql` 不在 PATH 时请使用它的完整路径。

> 脚本会 `DROP TABLE IF EXISTS` 后重建 8 张表，**不要直接对已有数据的 `weixin` 库执行且不备份**。建议先确认库为空，或先备份/改用独立测试库。

导入后：

1. 在本地数据库中用自己的微信 AppSecret 更新占位值（不要修改并提交 SQL 文件）：
   ```sql
   UPDATE weixin.setting SET value = '你的微信AppSecret' WHERE name = 'appsecret';
   ```
2. 默认保留原项目的公开 AppID。若使用自己的小程序，请同时修改 `setting.appid` 与 `miniprogram/project.config.json` 中的 `appid`。
3. **不要把真实 AppSecret、数据库密码或完整数据库导出提交到 Git。**

### 3. 配置并启动后端

后端默认端口为 `8080`，数据库配置使用环境变量占位符。

1. 把 `backend/src/main/resources/application-local.properties.example` 复制为同目录的 `application-local.properties`，填写本机 MySQL 密码；也可以改用系统环境变量 `DB_PASSWORD`。
2. 在 IntelliJ IDEA 中打开 `backend` 目录，Project SDK 选择 JDK 17。
3. 运行 `com.example.order.OrderApplication`。命令行也可执行：
   ```bash
   cd backend
   ./mvnw spring-boot:run     # Windows: mvnw.cmd spring-boot:run
   ```
4. 访问 `http://127.0.0.1:8080/user/checkLogin`，应返回 HTTP 200 和类似 `{"credit":null,"isLogin":false}` 的 JSON。

可配置环境变量（均有本机默认值）：

| 变量 | 默认值 | 说明 |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/weixin?...` | MySQL 连接地址 |
| `DB_USERNAME` | `root` | MySQL 用户名 |
| `DB_PASSWORD` | 空 | 本机数据库密码，不要写入仓库 |
| `APP_HOST` | `http://localhost:8080` | 拼接图片地址用的后端主机地址 |

更完整的后端启动说明、接口清单和业务规则见 [backend/README.md](backend/README.md)。

### 4. 打开小程序

1. 在微信开发者工具中导入 `miniprogram` 目录。
2. 使用自己的 AppID（`project.config.json` 中的 `appid` 可在本地修改；不要把 `project.private.config.json` 提交到仓库）。
3. 本地调试时在开发者工具生成的 `project.private.config.json` 中把 `urlCheck` 设为 `false`，否则会拦截本地 HTTP 请求。
4. 确认 [miniprogram/utils/config.js](miniprogram/utils/config.js) 中的 `baseUrl` 是 `http://127.0.0.1:8080`，然后点击「编译」。

> `127.0.0.1` 只在电脑上的开发者工具模拟器中有效；真机访问需改成已备案的 HTTPS 域名，并在微信公众平台配置服务器域名。

## 接口概览

| 方法 | 路径 | 作用 |
|---|---|---|
| GET | `/user/checkLogin` | 检查登录状态 |
| GET | `/user/login?js_code=...` | 微信登录 |
| GET | `/food/index` | 首页轮播图、广告图、分类图 |
| GET | `/food/list` | 分类、菜品和满减规则 |
| POST | `/food/createOrder` | 创建订单 |
| POST | `/food/getOrderById` | 订单详情 |
| GET | `/food/orderlist?last_id=0&row=10` | 订单列表（游标分页） |
| POST | `/food/commentOrder` | 保存订单备注 |
| POST | `/food/pay` | 模拟支付并扣减库存 |
| GET | `/food/record` | 已支付订单的消费记录 |

详细请求体、返回结构、价格/满减/库存/权限规则见 [backend/README.md](backend/README.md)。

## 测试与持续集成

```bash
# 后端：编译并运行测试（需要 JDK 17+）
cd backend
./mvnw -B test        # Windows: mvnw.cmd -B test

# 小程序：检查全部 JavaScript 语法（需要 Node.js）
cd ..
find miniprogram -path '*/node_modules' -prune -o -name '*.js' -print0 | xargs -0 -n1 node --check
```

- 本次整理时在本机使用 Maven Wrapper 实际运行后端测试：**1 个测试通过，0 失败，BUILD SUCCESS**，并完成小程序 **12/12** 个 JS 文件语法检查；后端 mapper XML 文件格式正常。
- `.github/workflows/ci.yml` 已在本仓库 GitHub Actions 实际运行通过：主分支 push 使用 **JDK 17** 运行 `mvnw -B test`，并自动检查小程序 JavaScript 语法；`actions/setup-java` 已通过 Dependabot 升级至 v6，合并后的 CI 同样为 `success`。
- 后端公开测试目前只有 Spring 上下文加载；业务规则（金额、满减、库存、幂等、归属隔离）的验证记录见 [backend/README.md](backend/README.md)，正式发布前建议把关键业务场景补成可重复的自动化集成测试。

## 配置与发布安全

- 根目录 [.gitignore](.gitignore) 与 [backend/.gitignore](backend/.gitignore) 双重保护：本地数据库配置、`.env*`、证书私钥、日志、IDE、Maven 产物、微信私有配置、`dist/` 均不入库。
- 仓库中没有真实数据库密码、微信 AppSecret、用户 openid 或业务库导出；`database/weixin_init.sql` 仅包含脱敏后的表结构、分类、菜品和占位配置。
- 如果真实密钥曾进入 Git 历史，应立即到对应平台轮换，仅新增删除提交不足以让旧密钥失效。更多说明见 [SECURITY.md](SECURITY.md)。
- 本项目是本地演示，接入真实支付、公网部署或真机上线前还需要服务端鉴权/CSRF 加固、HTTPS、正式域名与生产日志策略。

## 协作与许可

欢迎提交 Issue 和 Pull Request，协作流程见 [CONTRIBUTING.md](CONTRIBUTING.md)。仓库采用 [MIT License](LICENSE)。
