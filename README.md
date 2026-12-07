# 曜程 HyperMile

一款面向纯电车主的极简离线充电账本与满电校准追踪 Android 应用（Jetpack Compose + Room）。

## 核心功能

- **充电记账与账本明细**：支持家充 / 公共充电记录（电费、停车费、充电量、总里程、满电续航与备注），内置图标化紧凑明细行与快捷筛选。
- **每周满充校准提醒**：跟踪距上次充满电的天数，可自定义周期与提前提醒天数，自动按时提醒校准电池表显续航。
- **费用与电耗统计**：
  - 家充 / 公充 / 停车费支出结构拆解
  - 折算每公里成本（仅充电费 & 综合费用）、百公里电耗、日均 / 月均里程与充电间隔
  - **满电续航趋势折线图**（支持点按节点查看明细）
  - **费用趋势柱状图**（支持「月度 / 年度」一键切换，点击柱体查看费用构成）
  - 常去公共充电地点排行
- **双套视觉风格**：内置「极简座舱（浅色 / 深色）」与「轻盈卡片（6 套配色方案）」，支持实时切换与跟随系统深色模式。
- **多车管理 & 本地 JSON 备份**：完全离线运行，支持一键导出与恢复 JSON 数据备份。

## 本地构建

环境要求：JDK 17、Android SDK (API 34)、Gradle 8.5。

```bash
# 运行单元测试
gradle testReleaseUnitTest

# 构建 Debug APK
gradle assembleDebug

# 构建 Release APK（未配置签名时自动回退到 debug 签名）
gradle assembleRelease
```

### 配置本地 Release 签名（可选）

不要将签名文件或密码提交到 Git 仓库。在本地 `local.properties`（已被 `.gitignore` 忽略）中添加：

```properties
signing.storePassword=YOUR_STORE_PASSWORD
signing.keyAlias=hypermile
signing.keyPassword=YOUR_KEY_PASSWORD
```

然后运行 `./scripts/build_apk.sh` 即可自动生成干净的 `CN=HyperMile` 证书（若尚不存在）、跑完测试并输出 `dist/HyperMile-v<version>.apk`。

## GitHub Actions 自动编译

- 推送到 `main` 或发起 PR 时，自动运行单元测试并构建 Debug APK（可在 Actions Artifact 下载）。
- 推送 `v*` 标签（如 `v1.1.2`）时，自动编译 Release APK 并创建 GitHub Release。
- 如需让 GitHub Releases 使用与本地一致的正式签名，可在仓库 `Settings → Secrets and variables → Actions` 中添加以下 4 个 Secret：
  - `HYPERMILE_KEYSTORE_BASE64`（`base64 -w 0 app/hypermile-release.jks`）
  - `HYPERMILE_KEYSTORE_PASSWORD`
  - `HYPERMILE_KEY_ALIAS`
  - `HYPERMILE_KEY_PASSWORD`
