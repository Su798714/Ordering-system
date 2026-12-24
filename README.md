# 点餐系统（微信小程序 + Spring Boot）

一个基于微信小程序原生框架和 Spring Boot 的点餐系统，覆盖微信登录、首页轮播、菜品分类、购物车、满减下单、订单列表与详情、备注、模拟支付、库存扣减和消费记录等完整流程。

> 支付接口是用于学习演示的模拟支付，不接入真实微信支付；默认仅适合在本机微信开发者工具中运行。

## 功能

- 微信登录：`wx.login` 获取 code，后端调用 `jscode2session` 换 openid，使用 `JSESSIONID` 维持会话
- 首页：轮播图、广告图、分类图
- 菜单：按分类展示有库存的在售菜品，显示满减活动
- 购物车与下单：前端购物车、服务端校验价格、库存和数量，计算满减后的实付金额
- 订单：订单列表游标分页、订单详情、备注、模拟支付
- 库存：支付成功后事务内扣减库存，库存不足不会继续
- 消费记录：按已支付订单展示历史消费
- 静态资源：首页图片、菜品图片由后端提供；支付、订单数据存储于 MySQL

## 技术栈

| 部分 | 技术 |
|---|---|
| 小程序 | 微信小程序原生框架、WXML、WXSS、JavaScript、WXS |
| 后端 | Java 17、Spring Boot 4.1.0、MyBatis-Plus 3.5.15 |
| 数据库 | MySQL，业务库 `weixin` |
| 构建 | Maven Wrapper（`mvnw` / `mvnw.cmd`） |

## 目录结构

```text
.
├─ miniprogram/                     # 微信小程序前端
│  ├─ pages/                        # 首页、菜单、订单、消费记录
│  ├─ components/                   # 自定义导航栏
│  ├─ images/                       # 小程序本地图标
│  ├─ utils/                        # 请求封装、Cookie、购物车动画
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
├─ dist/                            # 生成的 ZIP 包（不提交）
├─ .gitignore
└─ README.md
```

## 快速开始

### 1. 准备环境

- JDK 17
- MySQL（本机开发时使用 `localhost:3306`）
- IntelliJ IDEA（或能运行 Java 的命令行）
- 微信开发者工具

### 2. 准备数据库

在 MySQL 中准备业务库 `weixin`，需要包含这些表：`setting`、`category`、`food`、`order1`、`order_food`、`user`（项目还保留了 `admin`、`chat_message` 两张表）。

数据库的菜单和配置数据不在本仓库中（为避免误提交 AppSecret 和用户信息，仓库未包含真实数据库导出）。可以从你的本地数据库备份初始化，并确保：

- `setting.appid` 与小程序使用的 AppID 一致；
- `setting.appsecret` 填写自己的小程序 AppSecret，**不要提交到仓库**；
- `category`、`food` 有分类和菜品数据，`food.image_url` 指向 `static/uploads/images/` 下已有的图片。

### 3. 配置并启动后端

后端默认端口为 `8080`，数据库配置使用环境变量占位符，不包含真实密码。

1. 把 `backend/src/main/resources/application-local.properties.example` 复制为同目录的 `application-local.properties`，填写本机 MySQL 密码；或者在 IDEA 运行配置/系统环境变量中设置 `DB_PASSWORD`。
2. 在 IntelliJ IDEA 中打开 `backend` 目录，Project SDK 选择 JDK 17。
3. 运行 `com.example.order.OrderApplication`。
4. 访问 `http://127.0.0.1:8080/user/checkLogin`，应返回 HTTP 200 和类似 `{"credit":null,"isLogin":false}` 的 JSON。

可配置环境变量（均有本机默认值）：

| 变量 | 默认值 | 说明 |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/weixin?...` | MySQL 连接地址 |
| `DB_USERNAME` | `root` | MySQL 用户名 |
| `DB_PASSWORD` | 空 | 本机数据库密码 |
| `APP_HOST` | `http://localhost:8080` | 拼接图片地址用的后端主机地址 |

更完整的后端启动说明、接口清单和业务规则见 [backend/README.md](backend/README.md)。

### 4. 打开小程序

1. 在微信开发者工具中导入 `miniprogram` 目录。
2. 使用自己的 AppID（`project.config.json` 中的 `appid` 可在本地改成自己的；不要把 `project.private.config.json` 提交到仓库）。
3. 本地调试时在工具生成的 `project.private.config.json` 中把 `urlCheck` 设为 `false`，否则开发工具会拦截本地 HTTP 请求。
4. 确认 [miniprogram/utils/config.js](miniprogram/utils/config.js) 中的 `baseUrl` 是 `http://127.0.0.1:8080`，然后点击“编译”。

> `127.0.0.1` 只在电脑上的开发者工具模拟器有效；真机访问时需把 `baseUrl` 改成已备案的 HTTPS 域名，并在微信公众平台配置服务器域名。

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

## 安全与发布注意

- 不要提交 `backend/src/main/resources/application-local.properties`、`DB_PASSWORD` 的值、微信 AppSecret、数据库真实导出或含个人信息的截图。
- `miniprogram/project.private.config.json` 是微信开发者工具的本地配置，已在 `.gitignore` 中忽略。
- 不要提交 `backend/target/`、`.idea/`、依赖包和编译生成的 JAR；需要发布二进制文件时请放到 GitHub Releases，而不是主分支。
- 如果曾把真实密码或 AppSecret 提交到 Git 历史，需要立即更换数据库密码/重置 AppSecret，并清理历史提交；仅仅再提交一个删除提交是不够的。
- 仓库当前不附带数据库初始化 SQL 和真实微信登录凭证；公开分享前请确认你拥有所用图片、文本和代码的发布权利。
