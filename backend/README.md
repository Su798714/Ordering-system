# Ordering-system 后端

本后端根据仓库中微信小程序前端的请求和页面字段实现，覆盖登录、首页、菜单、下单、订单列表、订单详情、备注、支付和消费记录。

## 技术栈与配置

- Java 17
- Spring Boot 4.1.0
- MyBatis-Plus 3.5.15
- MySQL，业务库为 `weixin`
- 端口 `8080`

数据库地址、用户名、密码、`host` 和微信 `jscode2session` 地址都在 `src/main/resources/application.properties` 中通过环境变量或默认值配置，文件中不再写死数据库密码。运行前确认 MySQL 服务已启动，`weixin` 库中已有 `setting`、`category`、`food`、`order1`、`order_food`、`user` 等表和数据。

### 本机数据库配置

`application.properties` 使用以下占位符：

```properties
spring.datasource.url=${DB_URL:jdbc:mysql://localhost:3306/weixin?...}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:}
host=${APP_HOST:http://localhost:8080}
```

本机启动时任选一种方式提供数据库密码：

1. 把 `src/main/resources/application-local.properties.example` 复制为同目录的 `application-local.properties`，填写本机 MySQL 密码。这个文件已被 `.gitignore` 忽略，不会提交。
2. 在 IDEA 的运行配置或系统环境变量中设置 `DB_PASSWORD`。需要时可以同时设置 `DB_URL`、`DB_USERNAME`、`APP_HOST`。

GitHub 仓库中不包含真实的数据库密码、微信 AppSecret 或本地私有配置文件。

## 启动

1. 确认 MySQL 服务正在运行，且 8080 没有被其他程序占用。
2. 在 IntelliJ IDEA 中打开本目录（`backend`），Project SDK 选择 JDK 17。
3. 运行 `com.example.order.OrderApplication`。
4. 浏览器或 curl 访问 `http://127.0.0.1:8080/user/checkLogin`，应返回类似 `{"credit":null,"isLogin":false}` 的 200 JSON。
5. 在微信开发者工具中打开小程序目录并编译运行。本地开发时在 `project.private.config.json` 中把 `urlCheck` 设为 `false`，模拟器即可访问本地 HTTP 后端；该私有配置不提交到仓库。
6. 需要重新构建时，在 `backend` 目录执行 `mvnw.cmd clean package`（需要先配置 JDK 17）；也可以直接用 IDEA 的 Maven 工具窗口执行。

## 接口

| 方法 | 路径 | 作用 | 需要登录 |
|---|---|---|---|
| GET | `/user/checkLogin` | 检查 `session.user` 是否存在 | 否 |
| GET | `/user/login?js_code=...` | 用 `wx.login` 的 code 换 openid，并把用户写入 session | 否 |
| GET | `/food/index` | 首页轮播图、广告图、分类图和满减规则 | 是（未登录返回空对象） |
| GET | `/food/list` | 按分类返回有库存的在售菜品及满减规则 | 否 |
| POST | `/food/createOrder` | 按 `{ "order": [{ "id": 菜品ID, "number": 数量 }] }` 创建订单 | 是 |
| POST | `/food/getOrderById` | 按 `{ "id": 订单ID }` 查询本人订单详情 | 是 |
| GET | `/food/orderlist?last_id=0&row=10` | 按订单 id 倒序的游标分页列表 | 是 |
| POST | `/food/commentOrder` | 按 `{ "id": 订单ID, "comment": "备注" }` 保存本人备注 | 是 |
| POST | `/food/pay` | 按 `{ "id": 订单ID }` 模拟支付成功 | 是 |
| GET | `/food/record` | 返回本人已支付订单的消费记录 | 是 |

所有接口返回 JSON，错误使用 HTTP 400/401/404/409，不使用 `code: 0`（前端会把 `code: 0` 当失败）。

## 业务规则

- `/food/list` 只返回 `status = 1`、`delete_time IS NULL` 且 `remaining > 0` 的菜品；分类按 `sort, id` 排序，菜品按 `id` 排序，菜品 `image_url` 会拼成 `host + /static/uploads/...`。
- 下单时前端传来的名称和价格一律不信任，后端按数据库中的当前单价重新计算小计。满足满减门槛时，取可用优惠中减免金额最大的一项；`order1.price` 是优惠后的实付金额，`order1.promotion` 是优惠金额，`order1.number` 是所有商品数量之和。
- 下单只校验库存，支付成功时才原子扣减 `food.remaining`；支付失败/库存不足会回滚，不会出现负库存。
- 支付会锁定订单行（`SELECT ... FOR UPDATE`），同一订单重复调用 `/food/pay` 保持幂等：不会再次扣库存、不会重复累加 `user.price`，也不会改写 `pay_time`。
- `/food/record` 只返回 `is_pay = 1` 且 `pay_time` 非空的订单，按支付时间倒序。
- `/food/orderlist` 的 `last_id` 是上一页最后一条订单的 id；首页传 0，后续请求传上一页返回的 `last_id`。
- 订单详情中的取餐号为 `A` + 14 位补零订单号，订单号为 `WX` + 同样后缀；时间格式为 `yyyy-MM-dd HH:mm:ss`。
- 订单只允许本人查看、备注和支付；访问别人的订单返回 404，未登录返回 401。
- `food.image_url` 当前库里是 `images/1.jpg`，后端会拼成 `http://.../static/uploads/images/1.jpg`；图片和默认资源从 `classpath:/static/static/uploads/` 提供。

## 数据库备注

当前 `weixin` 库使用到的表：`admin`、`category`、`chat_message`、`food`、`order1`、`order_food`、`setting`、`user`。

`food.remaining` 是余额库存，`order1.diner_count` 是就餐人数（前端暂未使用，当前默认写入 1）。少部分 2024 年的历史订单没有对应的 `order_food` 明细，订单列表会显示占位名称“历史订单”，新订单不受影响。

## 测试

`src/test/java/com/example/order/OrderApplicationTests.java` 已改为只加载 Spring 上下文的普通测试，原来会运行代码生成器并写入工程外目录的逻辑已移除。

> 当前仓库内可自动执行的测试只有上述 Spring 上下文加载（1 个测试）；以下为前期开发过程中的临时验证记录，对应脚本未包含在仓库中，不能由 CI 直接复现。重要业务规则建议后续补成可重复的自动化集成测试。

本次开发另外验证了：

- `mvn test` 通过；
- 克隆 `weixin` 到临时测试库后，通过 HTTP 完成登录、菜单、下单、满减、备注、支付、库存扣减、幂等支付、消费记录、订单列表分页、用户隔离和库存不足回滚等 85 项断言；
- 用 Node 加载前端真实的 `utils/fetch.js`，验证了 Cookie 的保存/回传、GET 数据参数、POST JSON、下单到支付到记录的主流程，共 21 项断言；
- 原始 `weixin` 库没有被测试写入，临时测试库在验证后清理。
