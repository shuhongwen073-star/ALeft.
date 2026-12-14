# ALeft.

把每次专注，变成一次起飞。

ALeft. 是一款「模拟飞行」主题的专注效率应用：选航线 → 领登机牌 → 起飞开始专注 → 白噪音 + 语音播报 → 降落结束 → 生成飞行记录、解锁机场图鉴与成就。

## 技术栈

Kotlin · Jetpack Compose (Material 3) · MVVM + Repository · Hilt · Room · DataStore · Navigation Compose · Coroutines/Flow · MapLibre（待接入）· Media3（待接入）

## 文档

- [产品需求 PRD](docs/PRD.md)
- [技术架构](docs/ARCHITECTURE.md)
- [UI 设计规范](docs/UI_DESIGN.md)
- [UI 流程](docs/UI_FLOW.md)
- [项目状态](docs/PROJECT_STATE.md)

## 构建

本地手机端（aarch64 proot）无法编译 Android 工程；由 GitHub Actions 云端构建（`.github/workflows/build.yml`）：

```bash
./gradlew test testDebugUnitTest
./gradlew assembleDebug
```

APK 产物：`app/build/outputs/apk/debug/*.apk`
