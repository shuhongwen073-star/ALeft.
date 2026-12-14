# 贡献指南（CONTRIBUTING）

感谢你愿意为 ALeft. 做贡献！请花几分钟阅读本指南。

## 行为准则

参与本项目即视为同意遵守 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)。

## 如何贡献

1. **报告问题**：在 Issues 中描述问题，附上复现步骤、设备/系统信息（不含个人敏感信息）。
2. **提出功能**：先开 Issue 讨论，再动手实现，避免白做。
3. **提交代码**：Fork 本仓库 → 新建分支 → 提交 → 发起 Pull Request。

## 开发环境

- JDK 17
- Android SDK（compileSdk 35）
- Gradle 8.11（仓库已含 Wrapper）

## 构建与测试

```bash
./gradlew test testDebugUnitTest   # 单元测试（含 Robolectric）
./gradlew assembleDebug            # Debug APK
```

## 代码规范

- Kotlin，遵循官方代码风格（`kotlin.code.style=official`）。
- 新增逻辑请补充单元测试（状态机、数据层、纯逻辑）。
- 提交信息简洁描述改动（如 `Fix ...` / `Add ...`）。
- 多模块单向依赖：`app → feature/* → core/*`，feature 之间不直接依赖。

## 隐私与合规红线

- **禁止提交** API 密钥、令牌、keystore、个人信息到仓库。
- 新引入的素材（音频/图片/字体）**必须原创或明确授权**，并在 NOTICE 中登记。
- 不接入任何追踪/分析 SDK。

## Pull Request 流程

1. 确保测试通过。
2. 描述改动内容与动机。
3. 等待 CI 构建通过与代码评审。

谢谢！
