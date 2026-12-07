# HyperMile 项目协作规范

## 1. 隐私与安全红线（公开仓库强制要求）

- 本仓库对应公开 GitHub 仓库 `https://github.com/yinchaow/HyperMile`。
- **严禁提交任何个人敏感信息**：包括真实姓名/姓名缩写、城市/省市、邮箱、手机号、局域网 IP、本机绝对路径（如 `/home/...`）、密钥库文件（`*.jks` / `*.keystore`）或明文签名密码。
- **签名证书规范**：生成 Release 证书时，`-dname` 只允许使用纯项目标识 `"CN=HyperMile"`，不得填写 `O=`、`OU=`、`L=`、`ST=` 等个人或地域字段。
- **签名凭据管理**：`app/build.gradle.kts` 和 `scripts/build_apk.sh` 只能通过环境变量（`HYPERMILE_KEYSTORE_PASSWORD`、`HYPERMILE_KEY_ALIAS`、`HYPERMILE_KEY_PASSWORD`）或已被 `.gitignore` 忽略的 `local.properties` 读取凭据；未配置时优雅回退到 debug 签名。

## 2. 版本发布与 GitHub 同步流程

- 每次代码变更并准备发布新版本时：
  1. 在 `app/build.gradle.kts` 中递增 `versionCode` 并更新 `versionName`。
  2. 运行 `./scripts/build_apk.sh`，确认单元测试全部通过且 `apksigner` 校验签名正常。
  3. 提交前执行隐私扫描，确认暂存区零个人信息、零明文密码、零临时预览文件。
  4. 推送 `main` 分支至 `origin`，并按版本号打 `v<versionName>` 标签推送，以触发 GitHub Actions 自动编译与 Release 发布。

## 3. UI 设计约定

- 界面坚持自然中文表达，不引入不必要英文，不使用生造缩略词或多余圆点间隔符 `·`。
- 所有功能迭代需同步维护「极简座舱（Craft）」与「轻盈卡片（Classic）」两套视觉风格。
- 设置页保留版本号与 `yinchaow` 开发者信息。
