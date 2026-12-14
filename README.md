# ALeft.

> 把每次专注，变成一次起飞。

ALeft. 是一款「模拟飞行」主题的专注效率应用。选择出发与目的地机场、规划航线、领取登机牌后「起飞」，屏幕上的飞机沿航线在地图上飞行，伴随白噪音与语音播报；专注结束「降落」，生成飞行记录，并解锁机场图鉴、成就与统计。

---

## 功能介绍

- **全球机场数据库**：内置 OurAirports 公开数据（约 4822 座大型/中型机场，覆盖 236 个国家/地区），支持 IATA/ICAO/名称/城市搜索与国家筛选。
- **航线规划**：大圆航线计算、飞行距离与预估时长。
- **登机牌**：自动生成航班号/记录编号/登机口/座位，支持主题切换、保存与分享。
- **模拟飞行**：起飞/巡航/降落，实时计时、已飞/剩余时间与距离、飞机沿航线移动、暂停/恢复/取消。
- **全球地图**：MapLibre 地图（深/浅色）、机场标记、航线绘制、镜头跟随。
- **飞行记录**：历史飞行与详情、完成率统计。
- **机场图鉴 / 成就**：飞抵机场收集、基于真实飞行数据解锁成就。
- **白噪音与语音播报**：程序化合成的原创环境音（雨/雷/客舱/风/海浪/森林）+ 中文语音播报。
- **专注辅助**：中断记录、专注提醒、允许名单（仅记录，不监控、不强制关闭其他应用）。
- **主题与设置**：深色/浅色/跟随系统、地图/飞机/登机牌主题、语言/震动/音频/通知设置。
- **数据备份**：JSON 导出 / 恢复。

> 说明：本应用为「模拟飞行」专注工具，**不构成真实航空导航**。

---

## 技术架构

| 层 | 技术 |
|----|------|
| 语言 / UI | Kotlin · Jetpack Compose (Material 3) |
| 架构 | MVVM + Repository（单向数据流） |
| DI | Hilt |
| 数据 | Room · DataStore (Preferences) |
| 导航 | Navigation Compose（类型安全路由） |
| 异步 | Coroutines + Flow |
| 地图 | MapLibre Native (Android) |
| 音频 | Media3 (ExoPlayer) · Android TextToSpeech |

**多模块结构**：

```
app
core/{common, designsystem, data, map, media}
feature/{home, plan, boarding, flight, flights, stats, collection, audio, settings}
```

详细设计见 [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)。

---

## 页面截图位置

截图存放于 `docs/screenshots/`（待补充）。安装后可对以下页面截图：首页、机场选择、航线规划、登机牌、飞行、统计、图鉴、成就、音频、设置。

---

## 安装方法

1. 前往本仓库 **Releases** 页面下载最新 `aleft-debug.apk`（或正式签名版）。
2. 在 Android 8.0+（API 26+）设备上安装（需允许「安装未知来源应用」）。

---

## 编译方法

要求：**JDK 17**、**Android SDK（compileSdk 35）**。

```bash
# 运行单元测试（含 Robolectric 数据库/状态机测试）
./gradlew test testDebugUnitTest

# 构建 Debug APK
./gradlew assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`。

> 本仓库 CI 使用 GitHub Actions 自动构建（`.github/workflows/build.yml`）。

---

## 数据来源

机场数据来自 **[OurAirports](https://ourairports.com/data/)**（Public Domain，公有领域），未做任何编造或修改字段值。详见 [docs/AIRPORT_DATA.md](docs/AIRPORT_DATA.md)。

环境音为**程序化合成的原创音频**，无第三方版权。

---

## 地图版权

- 地图引擎：[MapLibre Native](https://maplibre.org/)（BSD-2-Clause）。
- 地图数据：**© OpenStreetMap contributors**（ODbL）。
- 瓦片服务：OpenStreetMap 标准瓦片（需署名，受合理使用频率限制）。

> 本应用**不将 OpenStreetMap 公共瓦片服务器当作无限制免费服务**。正式发布请更换为自托管或授权的瓦片源。详见 [docs/MAP_SERVICE.md](docs/MAP_SERVICE.md)。

---

## 隐私说明

- 所有数据（飞行记录、登机牌、设置、收藏）**仅存储在设备本地**，不上传任何服务器。
- 无第三方分析、无广告、无账号系统、无追踪。
- 地图瓦片加载时会向瓦片服务发起网络请求（不含个人身份信息）。
- 详见 [PRIVACY.md](PRIVACY.md)。

---

## 贡献指南

欢迎贡献！请先阅读 [CONTRIBUTING.md](CONTRIBUTING.md) 与 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)。

---

## 开源协议

本项目采用 **[Apache License 2.0](LICENSE)**。

第三方组件版权声明见 [NOTICE](NOTICE)。
