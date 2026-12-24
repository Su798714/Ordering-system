# Changelog

所有值得记录的变更都会写在本文件。格式参考 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)。

## [Unreleased]

### Added

- 根目录 `LICENSE`、`.editorconfig`、`CONTRIBUTING.md`、`SECURITY.md`。
- GitHub Actions CI：JDK 17 下运行 Maven 测试，并检查小程序 JavaScript 语法。
- Dependabot：监控 Maven 与 GitHub Actions 依赖更新。
- Issue 表单与 Pull Request 检查模板。

### Fixed

- 恢复根目录 `.gitignore` 对本地数据库配置、`.env` 及证书私钥的忽略规则。
- 修正 README：移除不存在的 `dist/` 目录及实际未使用的 WXS 描述，补充测试、CI 与发布安全说明。

### Changed

- 合并 Dependabot PR #2，将 `actions/setup-java` 从 v4 升级到 v6；主分支 CI 在 JDK 17 下通过。

## [0.1.0] - 2026-12-24

### Added

- 微信小程序点餐前端：首页、菜单、购物车、下单、订单列表与详情、备注、模拟支付、消费记录。
- Spring Boot 后端：微信 `jscode2session` 登录、JSESSIONID 会话、MyBatis-Plus 数据访问、服务端金额计算、满减、支付幂等与事务库存扣减。
- 脱敏数据库初始化脚本：建库建表并写入演示分类、菜品与配置。
- 后端 README：启动方式、接口清单、业务规则与测试说明。
