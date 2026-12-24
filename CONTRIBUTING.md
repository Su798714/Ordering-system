# 参与贡献

欢迎提交 Issue 和 Pull Request。多人协作时建议：

1. 每个任务先建 Issue，说明复现步骤或需求、验收标准；
2. 从最新 `main` 创建分支，例如 `feat/cart-promotion`、`fix/order-ownership`、`docs/setup`；
3. 完成后提交 PR，关联 `Closes #123`，至少一名成员检查改动；
4. CI 通过后再合并，合并后删除旧分支。

## 本地检查

```bash
# 后端（JDK 17+；Windows 可改用 mvnw.cmd）
cd backend
./mvnw -B test

# 小程序 JavaScript 语法检查
cd ..
find miniprogram -path '*/node_modules' -prune -o -name '*.js' -print0 | xargs -0 -n1 node --check
```

提交前请确认：

- 未提交 `application-local.properties`、真实数据库密码、AppSecret、用户 openid、Cookie 或数据库导出；
- 未提交 `backend/target/`、`dist/`、`.idea/`、`project.private.config.json`、日志与证书私钥；
- 涉及接口或页面时同步更新 `README.md` / `backend/README.md`；
- 不在公开 Issue、PR 或截图中保留敏感信息。

更详细的接口与业务规则见 [backend/README.md](backend/README.md)，安全说明见 [SECURITY.md](SECURITY.md)。提交贡献即表示同意按 [MIT License](LICENSE) 发布。
