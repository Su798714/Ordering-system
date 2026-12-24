# 安全说明

## 报告问题

请不要在公开 Issue 中粘贴真实 AppSecret、数据库密码、用户 openid、会话 Cookie 或完整数据库导出。请通过 GitHub 仓库的 **Security → Report a vulnerability** 私下联系维护者。

## 配置安全

- `backend/src/main/resources/application-local.properties`、根目录及子目录的 `.env*`、证书私钥文件均已被 `.gitignore` 排除。
- 数据库密码通过 `DB_PASSWORD` 环境变量或本地 `application-local.properties` 注入；不要修改 `application.properties` 写入真实密码。
- 微信 AppSecret 只存放在本地数据库的 `setting.appsecret`，仓库 SQL 使用占位符 `YOUR_WECHAT_APPSECRET`。不要把真实值写回 SQL、README 或截图中。
- `miniprogram/project.private.config.json` 是微信开发者工具本地私有配置，不应提交。
- 如果密钥曾进入提交历史，请立即在对应平台轮换；仅删除文件不能使旧密钥失效。

## 运行边界

- 本项目为本地学习演示，支付为模拟支付，不处理真实资金，也不适合直接暴露到公网。
- 默认允许本地 HTTP 调试。真机或线上部署需要 HTTPS、备案域名和微信服务器域名配置，并更换演示账号口令、限制数据库账号权限。
- 开发时 `mybatis-plus.configuration.log-impl=StdOutImpl` 会输出 SQL 与参数，生产环境应关闭或改为脱敏日志。
- 当前自动化测试只覆盖 Spring 上下文加载；正式发布前应按 `backend/README.md` 的规则补充并用测试库运行完整业务集成测试。
