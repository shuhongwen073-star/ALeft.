# ALeft. 项目状态（PROJECT_STATE）

> 更新：2026-12-14 · 阶段：**基础 UI 完成（12 页面），待云端首次编译验证**

## 1. 状态概览

| 项 | 状态 |
|----|------|
| 项目骨架（Gradle 多模块） | ✅ 13 模块 |
| 基础 UI（12 个页面） | ✅ 已完成（临时数据 + 预留接口） |
| 全球机场数据库（OurAirports） | ✅ 实体/DAO/Repository/导入/搜索测试完成（见 AIRPORT_DATA.md） |
| 全球地图与航线系统（MapLibre） | ✅ 地图/深浅色/标记/航线/镜头/飞机图标（见 MAP_SERVICE.md） |
| 本地编译 | ❌ 不可行（手机端 aarch64，无 JDK/SDK/Gradle） |
| 云端构建（GitHub Actions） | ✅ 已配置，待 push 验证 |

## 2. 目录结构（13 模块）

```
app / core{common, designsystem, data}
feature{home, flight, flights, stats, settings, plan, boarding, collection, audio}
```

- `feature:plan`：机场选择 + 航线规划
- `feature:boarding`：登机牌 + 降落结果
- `feature:collection`：机场图鉴 + 成就
- `feature:audio`：音频（白噪音混音 + 语音播报）

## 3. 页面清单（12 页，均已实现）

首页 / 机场选择 / 航线规划 / 登机牌 / 飞行页 / 降落结果 / 历史记录 / 统计 / 机场图鉴 / 成就 / 音频 / 设置

## 4. UI 开发要点

- **统一设计语言**：`core:designsystem`（M3 主题 + 深/浅色 + 字体 + 图标目录 + 组件）。
- **统一图标**：语义键 → 矢量图标（`IconCatalog.iconFor(key)`）。
- **导航**：类型安全路由（`@Serializable` 路由 + `toRoute`），底部导航 4 Tab（首页/图鉴/统计/设置）+ 飞行流程（机场选择→规划→登机牌→飞行→降落结果）。
- **数据接口**：所有数据经 `CatalogRepository` 接口注入；当前 `FakeCatalogRepository` 返回 `SampleData`（明确标注临时），正式阶段替换为 Room/网络实现，UI 无需改动。
- **状态**：飞行状态机（`core:common` 纯 Kotlin）+ 计时（暂停/恢复/降落/放弃/结算）。

## 5. 已知取舍（下一迭代）

- **MapLibre / Media3**：版本已锁定，未接入（地图区域、白噪音真实播放为占位）。
- **Room 写回**：飞行结算暂不写 Room（`FlightRepository` 接口已预留）；历史/统计用临时数据。
- **起飞/降落过渡动画**：未实现（飞行页直接从巡航开始）。
- **release 签名**：CI 当前只出 debug APK。

## 6. 验收标准

- 首个验收：**GitHub Actions 首次 `assembleDebug` 绿色通过**。
- 本机已通过静态校验（版本目录/依赖别名/模块/XML/Kotlin 结构）。
