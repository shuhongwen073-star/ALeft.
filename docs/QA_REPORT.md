# ALeft. 全项目质量检查报告（QA_REPORT）

> 日期：2026-12-14 · 范围：全部源代码（约 125 个 Kotlin 文件，14 个 Gradle 模块）
> 诚实声明：本环境为 aarch64 proot Ubuntu，**无 Android SDK/模拟器/真机**，故「运行时行为」（地图渲染、音频播放、页面导航交互、UI 渲染）**无法在本地验证**，只能通过「静态审查 + 云端 CI 编译/单元/数据库/状态机测试」验证。

---

## 1. 检查方法

| 方法 | 是否执行 | 说明 |
|------|----------|------|
| 静态代码审查 | ✅ | 通读全部关键源码，逐项核对 14 类问题 |
| 编译/构建测试 | ✅ | GitHub Actions `assembleDebug`（云端 x86_64） |
| 单元测试 | ✅ | `test`（JVM）+ `testDebugUnitTest`（含 Robolectric） |
| 状态机测试 | ✅ | `FlightEngineTest`（含后台恢复） |
| 数据库测试 | ✅ | Robolectric + 内存库（DAO / 统计 / 备份 / 中断） |
| ViewModel 测试 | ⚠️ 未编写 | 无 ViewModel 单测（见缺陷 #1） |
| UI 测试（Compose） | ❌ 未执行 | 需模拟器/真机，本地无 |
| 运行时验证 | ❌ 未执行 | 地图/音频/导航/通知需真机 |

---

## 2. 静态审查发现的问题与修复

### 严重（已修复）

1. **页面仍使用写死的演示数据**（违例「不能使用写死演示数据冒充正式统计」）
   - 6 个 ViewModel（Stats/Achievements/Encyclopedia/Flights/Home/AirportSelection）此前注入 `CatalogRepository`（`FakeCatalogRepository` 返回 `SampleData` 假数据）。
   - 修复：全部改注入真实仓库——`StatisticsRepository`、`AchievementRepository`、`CollectionRepository`、`FlightRepository`、`AirportRepository`；新增 `AirportEntity.toDomain()` 映射。

2. **机场数据库从未导入**（Room `airports` 表运行时为空）
   - 修复：新增 `AirportDataInitializer`，在 `MainActivity.onCreate` 异步执行 `ensureImported()`（幂等，版本未变不重导），真实 4822 座机场入库。

### 历史修复（本轮之前已修，记录在案）

| 问题 | 修复 |
|------|------|
| `TextStyle` 位置参数 | 改命名参数 |
| Room 蛇形列名 `iata_code` vs 驼峰 `iataCode` | 统一驼峰 |
| MapLibre `MapView` 包名错误 | `org.maplibre.android.maps.MapView` |
| `iconRotate` 传 Double | `.toFloat()` |
| 包名含 Java 关键字 `import` | 重命名 `ingest` |
| `AnimatedVisibility` 作用域（Box→Column） | 修复 |
| `AchievementEngine` 参数顺序（尾随 lambda） | 修复 |
| 第三方 action SDK 许可失败 | 改手动 `sdkmanager` |
| Maven Central 429 限流 | 加下载重试配置 |

---

## 3. 测试执行情况（诚实）

### 已通过（云端 CI 验证）

- **编译/构建**：`assembleDebug` 成功（APK 约 37.6MB）。
- **单元测试**（`test` + `testDebugUnitTest`）：
  - 状态机：`FlightEngineTest`（完整流程/取消/非法转移/重复完成/暂停恢复计时/**后台进程回收恢复**/自动完成/进度距离）。
  - 地理：`GeoTest`（Haversine/大圆/方位角）。
  - 成就：`AchievementEngineTest`（首飞/十次/飞抵城市/跨洲/夜航/持久/连续天数）。
  - 数据库（Robolectric + 内存库）：`AirportDaoTest`（搜索/国家/收藏/已访问）、`StatisticsRepositoryTest`、`BackupManagerTest`（导出恢复往返）、`FocusAssistRepositoryTest`、`BoardingPassDaoTest`。
  - 其他纯逻辑：`ThemeModeTest`、`BoardingPassFactoryTest`、`CsvAirportParserTest`、`MediaTest`。

### 未编写 / 未执行（不虚报）

- **ViewModel 测试**：未编写（无 ViewModel 单测）。
- **UI 测试**：未执行（Compose UI 测试需模拟器）。
- **运行时**：地图/音频/导航/通知的真机行为未验证。

---

## 4. 14 项检查清单结论

| # | 检查项 | 结论 |
|---|--------|------|
| 1 | 编译错误 | ✅ 已消除（多轮 CI 修复，最终绿色） |
| 2 | 运行错误 | ⚠️ 未验证（无真机） |
| 3 | 页面导航错误 | ✅ 静态审查通过（类型安全路由 + 底部导航 + 飞行流程闭环） |
| 4 | 数据库错误 | ✅ DAO 测试通过，列名/索引一致 |
| 5 | 飞行计时错误 | ✅ 时间戳计时，`FlightEngineTest` 覆盖暂停/恢复/后台恢复 |
| 6 | 后台恢复错误 | ✅ `FlightEngineTest`「进程回收恢复」用例通过 |
| 7 | 地图显示错误 | ⚠️ 未验证（需真机，MapLibre 原生 GL） |
| 8 | 机场搜索错误 | ✅ 已接线真实 `AirportRepository` + 启动导入；DAO 搜索测试通过 |
| 9 | 音频播放错误 | ⚠️ 未验证（Media3/TTS 需真机音频） |
| 10 | 权限问题 | ✅ 权限声明齐全；通知权限未授权时静默降级（不崩） |
| 11 | 内存问题 | ⚠️ 无泄漏测试；单例 ExoPlayer/MapController 生命周期已处理 |
| 12 | 性能问题 | ✅ 计时 1Hz ticker、Room 批量写、地图增量更新；无显著隐患 |
| 13 | 安全问题 | ✅ 无硬编码密钥；token 未入库；`.gitignore` 排除 keystore |
| 14 | 依赖冲突 | ✅ 版本目录锁定，CI 解析通过（media3 传递 kotlin-bom 无冲突） |

---

## 5. 仍然存在的缺陷（诚实列出）

1. **ViewModel 测试缺失**：各 feature 的 ViewModel 无单测。
2. **UI 测试缺失**：无 Compose UI 测试（需模拟器/真机）。
3. **运行时未验证**：地图渲染、音频播放、导航交互、通知需真机实测。
4. **机场导入竞态**：启动导入是异步的，若用户极快进入机场搜索，可能短暂看到空列表。
5. **多语言不完整**：仅 `app_name` 与提醒文案有英文资源，Compose 内硬编码中文未迁入资源（`AppLanguage` 设置已存，完整 i18n 待做）。
6. **release 签名未配置**：CI 仅出 debug APK。
7. **死代码未清理**：`CatalogRepository`/`FakeCatalogRepository`/`SampleData`/`Achievement`/`FlightRecordUi`/`AudioPreset` 已无引用，可删。
8. **地图瓦片源**：使用 CARTO 免费瓦片（合理使用限制），正式发布需换自托管/授权源。
9. **Robolectric 首次 CI 下载大依赖**：`android-all` jar 较大，偶发 Maven 429（已加重试）。

---

## 6. 结论

项目已**可编译、可装机（debug APK 37.6MB）、核心逻辑与数据层有自动化测试覆盖**。最严重的「写死演示数据」问题已在本轮修复——所有统计/成就/图鉴/历史/首页/机场搜索均接真实数据库。

**仍需真机验证**的运行时部分（地图/音频/导航/通知）与**待补的 ViewModel/UI 测试**是主要剩余项，已在缺陷列表中如实标注。
