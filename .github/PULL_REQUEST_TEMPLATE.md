## 变更说明

<!-- 这个 PR 做了什么、为什么需要？页面改动可附脱敏截图。 -->

## 关联 Issue

<!-- 例如 Closes #12 -->

## 变更类型

- [ ] 🐞 Bug 修复
- [ ] ✨ 新功能
- [ ] 🧪 测试 / 质量改进
- [ ] 📝 文档
- [ ] ♻️ 重构 / 工程化

## 验证记录

- [ ] 后端测试通过：`cd backend && ./mvnw -B test`（Windows 使用 `mvnw.cmd`）
- [ ] 小程序 JavaScript 语法检查通过
- [ ] 涉及接口时已更新 `backend/README.md` 并验证请求/响应示例
- [ ] 涉及 SQL 时已在独立测试库验证，不覆盖已有业务数据

补充说明：

## 安全与数据检查

- [ ] 未提交 `application-local.properties`、真实密码、AppSecret、Cookie、openid、数据库导出或用户数据
- [ ] 未提交 `backend/target/`、`dist/`、`.idea/`、`project.private.config.json` 或日志
- [ ] 涉及订单、支付、库存时保持服务端校验、金额计算和归属隔离
