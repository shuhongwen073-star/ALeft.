# ALeft. 技术架构设计

> 文档状态：**评审稿 v1.0**
> 包名：`com.aleft.app` · 仓库：`ALeft` · 语言：Kotlin · UI：Jetpack Compose (Material 3)
> 架构：MVVM + Repository（单向数据流）
> 构建策略：**本地（手机端 Harness）不参与编译，全部由 GitHub Actions 云端构建**（见 §12、§13）

---

## 0. 目标与约束

### 0.1 产品定位（假设，待确认）

ALeft. 是一款**飞行任务/飞行记录类应用**。核心能力假设如下，正式开发前请产品侧确认：

- 地图：实时定位、航迹记录与回放、航线/航点规划（MapLibre）。
- 飞行状态机：管理一次飞行从「待机」到「完成/中止」的完整生命周期。
- 音频：语音播报、告警音、可选录音（Media3）。
- 数据：飞行记录、航迹点、航点、飞行事件本地持久化（Room + DataStore）。

> 若实际业务不同（例如纯导航、物流、巡检），模块边界不变，仅 feature 内容与状态机语义需调整。

### 0.2 非功能目标

| 维度 | 目标 |
|------|------|
| 稳定性 | 飞行状态机崩溃后可恢复（状态持久化）；后台定位不掉链 |
| 性能 | 航迹点写入走批量 + 事务；地图数据源按视野增量加载 |
| 可测性 | 状态机、Repository 纯 JVM 可测（不依赖真机/模拟器） |
| 可维护 | 多模块 + 版本目录，模块单向依赖 |
| 可构建 | 云端 CI 一键出 APK；本地手机端只负责写代码 + push |

### 0.3 关键约束（来自手机端 Harness 环境实测）

手机端 Harness 是 Android 上的 proot Ubuntu 24.04（**aarch64**），实测结论：

1. **无法本地编译**：无 JDK、Gradle、Android SDK、Build Tools；且官方 Android build-tools 仅发布 x86_64 Linux 版，aarch64 需 qemu 模拟，不可行。
2. **可本地做**：写代码（工作区可写）、`git`（2.43.0）提交、`git push`（GitHub 可达）、生成文档与脚本。
3. 结论：**代码在手机上写 → push 到 GitHub → Actions 云端编译 → 下载 APK 安装**。架构必须为此链路服务（Gradle Wrapper 入库、版本目录锁定、无本地 SDK 依赖）。

---

## 1. 技术选型与版本矩阵

### 1.1 选型总表

| 领域 | 选型 | 基线版本 | 说明 |
|------|------|----------|------|
| 语言 | Kotlin | **2.1.20** | K2 编译器，Compose 编译器插件随 Kotlin 内置 |
| UI | Jetpack Compose + Material 3 | BOM **2024.12.01** | 统一用 BOM 锁版本 |
| 架构 | MVVM + Repository | — | 单向数据流（UDF） |
| DI | Hilt | **2.53** | KSP 处理注解 |
| 数据库 | Room | **2.6.1** | KSP 处理 |
| 配置存储 | DataStore (Preferences) | **1.1.1** | 轻量配置；飞行参数走这里 |
| 地图 | MapLibre Android SDK | **11.11.0** | 开源，无 Mapbox 鉴权 |
| 音频 | Media3 | **1.5.1** | ExoPlayer / MediaSession |
| 异步 | Coroutines + Flow | **1.9.0** | 结构化并发 |
| 序列化 | kotlinx-serialization | 1.7.3 | 航迹/配置序列化 |
| 构建 | Gradle + AGP | Gradle **8.11.1** / AGP **8.7.3** | JDK 17 |
| 编译 | JDK | **17 (Temurin)** | AGP 8.x 硬性要求 |
| KSP | com.google.devtools.ksp | **2.1.20-1.0.31** | 与 Kotlin 版本绑定 |

### 1.2 Android 平台配置

- `compileSdk = 35`，`targetSdk = 35`，`minSdk = 26`（Android 8.0，覆盖主流设备；MapLibre/Media3 均满足）。
- 启用 `buildConfig`、ViewBinding 不需要（纯 Compose）；开启 R8 混淆（release）。

### 1.3 兼容性说明

- AGP 8.7.x ↔ Gradle 8.9+ ↔ JDK 17 ↔ compileSdk 35：兼容。
- Kotlin 2.1.x ↔ Compose BOM 2024.12.x：兼容（Compose 编译器插件随 Kotlin 发布，版本=2.1.20）。
- Room 2.6.1 / Hilt 2.53 均走 KSP，KSP 版本必须严格对应 Kotlin 版本（`2.1.20-1.0.31`）。
- MapLibre 11.11.0 依赖 Maven Central，CI runner 可直连。

### 1.4 版本核验清单（实施前必做）

> 基线版本是「经验证可相互兼容」的稳定组合。团队若决定升级（Kotlin 2.4.x / AGP 9.x / MapLibre 12+），升级前必须按以下官方表重核，**不要凭感觉混搭**：
> - AGP ↔ Gradle ↔ JDK ↔ compileSdk：[AGP 版本兼容表](https://developer.android.com/build/releases/gradle-plugin)
> - KSP ↔ Kotlin：[KSP releases](https://github.com/google/ksp/releases)
> - Compose BOM：[Compose BOM 映射](https://developer.android.com/develop/ui/compose/bom/bom-mapping)

---

## 2. 模块结构（多模块 Gradle）

### 2.1 模块清单

```
ALeft/
├── app/                      # 应用壳：Application、MainActivity、NavHost、Hilt 装配
├── core/
│   ├── common/               # 通用：Result/错误模型、调度器、扩展函数（无 Android 依赖）
│   ├── model/                # 领域模型（纯 Kotlin）
│   ├── designsystem/         # M3 主题、设计令牌、通用 Compose 组件
│   ├── database/             # Room：实体、DAO、数据库、迁移
│   ├── datastore/            # DataStore 封装：用户配置、飞行参数
│   ├── location/             # 位置服务抽象（前台/后台定位）
│   ├── map/                  # MapLibre 封装：图层、数据源、标记、航迹
│   ├── media/                # Media3 封装：播放、录音、TTS 播报
│   ├── flight/               # 飞行状态机（纯状态机 + 用例）
│   └── testing/              # 测试替身、规则、fixtures
└── feature/
    ├── home/                 # 首页仪表盘
    ├── map/                  # 地图 / 实时飞行
    ├── flight/               # 飞行控制 / 记录
    ├── flights/              # 历史记录列表 / 详情
    └── settings/             # 设置
```

### 2.2 依赖方向（强制规则）

```
app ──> feature/* ──> core/*
feature/* ──> core/*（单向）
core/database ──> core/model
core/flight   ──> core/model
core/map      ──> core/model, core/location
```

- **feature 之间禁止互相依赖**：页面跳转只通过 Navigation 路由，跨页数据只通过共享 ViewModel/Repository 或路由参数传递。
- **core/model、core/common、core/flight 保持纯 Kotlin**（不 import `android.*`），保证可 JVM 单测。
- `app` 是唯一知道「所有模块如何装配」的地方（Hilt 根、导航图、Application）。

### 2.3 版本目录（`gradle/libs.versions.toml` 摘录）

```toml
[versions]
agp = "8.7.3"
kotlin = "2.1.20"
ksp = "2.1.20-1.0.31"
composeBom = "2024.12.01"
hilt = "2.53"
room = "2.6.1"
datastore = "1.1.1"
maplibre = "11.11.0"
media3 = "1.5.1"
coroutines = "1.9.0"
navigationCompose = "2.8.5"
lifecycle = "2.8.7"
coreKtx = "1.15.0"
activityCompose = "1.9.3"

[libraries]
# compose / room / hilt / maplibre / media3 ...（略，见仓库 gradle/libs.versions.toml）
```

> 版本目录是 CI 可复现构建的关键：所有版本一处锁定，本地无 SDK 也能保证云端构建一致。

---

## 3. 分层架构（MVVM + Repository）

### 3.1 分层与数据流

```
┌─────────────────────────────────────────────┐
│ UI 层 (Compose)                              │  ← 只渲染 + 发意图，不碰业务
│   Screen / Composable                        │
└──────────────────┬──────────────────────────┘
                   │ UiState / UiEvent（单向）
┌──────────────────▼──────────────────────────┐
│ ViewModel（Hilt 注入）                        │  ← 持有 UiState(StateFlow)，暴露 UiEvent
│   把 UseCase 结果映射为 UiState               │
└──────────────────┬──────────────────────────┘
                   │ 调用
┌──────────────────▼──────────────────────────┐
│ Domain 层（UseCase，可选薄层）                 │  ← 编排 Repository，业务规则
└──────────────────┬──────────────────────────┘
                   │
┌──────────────────▼──────────────────────────┐
│ Repository 层（接口 + 实现）                    │  ← 聚合数据源，返回 Flow<Result<T>>
│  FlightRepository / MapRepository / ...       │
└──────────┬─────────────────────┬────────────┘
           │                     │
   ┌───────▼────────┐   ┌───────▼────────┐
   │ DataSource 本地 │   │ DataSource 设备 │  ← Room/DataStore · 定位/地图/音频
   └────────────────┘   └────────────────┘
```

### 3.2 关键约定

1. **单向数据流（UDF）**：UI 只通过 `ViewModel` 发事件，状态经 `StateFlow<UiState>` 下沉。不在 Composable 里直接读数据库/定位。
2. **Repository 返回 `Flow<Result<T>>`**，ViewModel 用 `stateIn(viewModelScope, ...)` 收敛。
3. **Hilt**：Repository 接口用 `@Binds` 绑定实现；DataSource 用 `@Provides`；ViewModel 用 `@HiltViewModel` + `@Inject`。
4. 异步统一走协程；`Dispatchers.IO` 注入化（测试可替换为 `StandardTestDispatcher`）。

```kotlin
// 统一结果类型（core/common）
sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val error: AppError) : Result<Nothing>
}

// ViewModel 示例（feature/flight）
@HiltViewModel
class FlightViewModel @Inject constructor(
    private val startFlight: StartFlightUseCase,
    private val flightState: FlightStateMachine,
) : ViewModel() {
    val uiState: StateFlow<FlightUiState> = flightState.state
        .map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FlightUiState.Idle)

    fun onEvent(event: FlightUiEvent) { /* 转发到用例/状态机 */ }
}
```

---

## 4. 页面导航体系（Navigation Compose）

### 4.1 导航图

使用 **Navigation Compose**，顶层用类型安全路由（`@Serializable` 对象，Kotlin 序列化）。

```
NavHost (app)
├── "home"        → HomeScreen          首页仪表盘
├── "map"         → MapScreen           地图 / 实时飞行（可带 flightId?）
├── "flight"      → FlightScreen        飞行控制 / 进行中
│      └── "flight/{flightId}"          指定记录详情
├── "flights"     → FlightsScreen       历史记录列表
│      └── "flights/{flightId}"         单条记录详情（航迹回放）
└── "settings"    → SettingsScreen      设置
```

### 4.2 路由定义

```kotlin
@Serializable object Home
@Serializable object Map
@Serializable data class Flight(val flightId: Long? = null)
@Serializable object Flights
@Serializable data class FlightDetail(val flightId: Long)
@Serializable object Settings
```

### 4.3 约定

- 底部导航（Material 3 `NavigationBar`）：Home / Map / Flights / Settings；`Flight` 为全屏页（从 Home/Map 进入），不入底部导航。
- 深链：`aleft://map`、`aleft://flights/{id}`（用于通知点击跳转）。
- 地图页 `Map` 支持接收 `flightId`，进入即恢复进行中的飞行状态。

---

## 5. 数据库设计（Room）

### 5.1 ER 关系

```
Aircraft (机型) 1 ── * FlightRecord (飞行记录)
FlightRecord 1 ── * FlightPoint   (航迹点, 时序)
FlightRecord 1 ── * FlightEvent   (飞行事件/日志)
FlightRecord 1 ── * Waypoint      (航点/航线)
```

### 5.2 实体定义（要点）

| 实体 | 表名 | 关键字段 | 索引/外键 |
|------|------|----------|-----------|
| `FlightRecord` | `flight_records` | id(PK 自增), name, aircraftId(FK), startTime, endTime, status, distanceM, maxAltitudeM, avgSpeedMps, durationSec, notes, createdAt, updatedAt | `aircraftId` |
| `FlightPoint` | `flight_points` | id, flightId(FK), timestamp, lat, lng, altitudeM, speedMps, headingDeg, accuracyM | 复合索引 `(flightId, timestamp)`，FK 级联删除 |
| `FlightEvent` | `flight_events` | id, flightId(FK), timestamp, type(枚举), severity, message | `(flightId, timestamp)` |
| `Waypoint` | `waypoints` | id, flightId(FK), seq, lat, lng, altitudeM, type | `(flightId, seq)` |
| `Aircraft` | `aircraft` | id, name, model, manufacturer, maxFlightTimeMin | — |

```kotlin
@Entity(tableName = "flight_points",
    foreignKeys = [ForeignKey(entity = FlightRecord::class,
        parentColumns = ["id"], childColumns = ["flightId"], onDelete = CASCADE)],
    indices = [Index(value = ["flightId", "timestamp"])])
data class FlightPoint(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val flightId: Long,
    val timestamp: Long,
    val lat: Double, val lng: Double,
    val altitudeM: Double, val speedMps: Double,
    val headingDeg: Float, val accuracyM: Float,
)
```

### 5.3 DAO 与查询要点

- 航迹写入：`@Insert` 批量 + `@Transaction`，后台定位时**攒批（如每 50 点或每 5s）一次性写入**，降低 IO 抖动。
- 查询航迹（回放）：`Flow<List<FlightPoint>> WHERE flightId = :id ORDER BY timestamp ASC`，配合 `Paging`（Room 原生支持 PagingSource）做视口增量加载。
- 统计：`@Query` 聚合 `SUM/MAX/AVG` 出飞行里程、最大高度、平均速度，避免内存里算。

### 5.4 迁移策略

- `exportSchema = true`，schema 导出到 `core/database/schemas/` 入库，CI 里跑 [Room 迁移测试](https://developer.android.com/training/data-storage/room/migrating-db-versions)。
- 升级原则：只加列/表（`ALTER TABLE ADD COLUMN`），破坏性变更走 `Migration` + 数据回填，禁止破坏式重建。

### 5.5 配置存储（DataStore）

用 **Preferences DataStore** 存轻量配置：用户偏好、地图样式、单位制、飞行参数默认值、上次飞行状态快照（用于崩溃恢复）。**不进 Room**，避免与结构化数据混淆。

---

## 6. 飞行状态机

### 6.1 状态定义

```kotlin
sealed interface FlightState {
    data object Idle : FlightState          // 待机（无飞行）
    data object Preflight : FlightState     // 起飞前检查
    data object Armed : FlightState         // 就绪待起飞
    data object Takeoff : FlightState       // 起飞中
    data class Airborne(val mode: Mode) : FlightState  // 飞行中（巡航/返航）
    data object Landing : FlightState       // 降落中
    data object Landed : FlightState        // 已落地
    data object Completed : FlightState     // 完成（正常归档）
    data object Aborted : FlightState       // 中止（异常结束）
}

enum class Mode { CRUISE, RETURN_TO_HOME, HOLD }
```

### 6.2 转移表

| 当前状态 | 事件 | 下一状态 | 副作用 |
|----------|------|----------|--------|
| Idle | `StartPreflight` | Preflight | 初始化记录草稿 |
| Preflight | `PassChecks` | Armed | — |
| Preflight | `FailChecks` | Aborted | 记录失败原因 |
| Armed | `Takeoff` | Takeoff | 开始写航迹 |
| Takeoff | `ReachAltitude` | Airborne(CRUISE) | 进入巡航 |
| Airborne | `ReturnHome` | Airborne(RTH) | 计算返航航线 |
| Airborne | `RTHReached` | Landing | — |
| Airborne | `LandNow` | Landing | — |
| Landing | `Touchdown` | Landed | — |
| Landed | `Finalize` | Completed | 归档记录 |
| 任意活动态 | `Abort(reason)` | Aborted | 落盘事件 + 紧急告警 |
| Aborted/Completed | `Reset` | Idle | 清理内存态 |

### 6.3 实现要点

1. **纯 Kotlin 状态机**（`core/flight`，不依赖 Android），输入事件、输出新状态 + 副作用列表，便于穷举单测。
2. **对外暴露 `StateFlow<FlightState>`**，每次转移**原子落盘**（DataStore 存 `(state, flightId, timestamp)` 快照），崩溃后启动时恢复。
3. 非法转移**不抛异常**，返回 `Rejected` 副作用并打日志，保证状态机不因误触卡死。
4. 状态变化驱动 UI 与后台服务（进入 Airborne → 启动前台定位；Landed → 停定位、开始归档）。

```kotlin
class FlightStateMachine(
    private val persistence: FlightStatePersistence,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val _state = MutableStateFlow<FlightState>(FlightState.Idle)
    val state: StateFlow<FlightState> = _state.asStateFlow()

    fun dispatch(event: FlightEvent): TransitionResult {
        val (next, effects) = transition(current, event)
        _state.value = next
        persist(next)
        return TransitionResult(next, effects)
    }
}
```

---

## 7. 地图数据架构（MapLibre）

### 7.1 分层

```
feature/map (MapScreen, MapViewModel)
        │
core/map  (MapController: 统一门面，封装 MapLibre MapView)
        │
MapLibre Native (org.maplibre.gl:android-sdk)
```

`core/map` 对外暴露领域化的 `MapController` 接口（`addTrack`、`updateAircraft`、`flyTo`、`drawRoute`），**不让 feature 直接碰 MapLibre 类型**，便于替换与测试。

### 7.2 数据源与图层

| 内容 | MapLibre 机制 | 数据来源 |
|------|---------------|----------|
| 底图 | Style（矢量/卫星） | 默认样式或本地 style.json |
| 实时飞机位置 | Symbol 图层 + GeoJSON Source（单点） | `core/location` |
| 航迹线 | Line 图层 + GeoJSON Source（LineString） | Room `FlightPoint` 增量 |
| 航线/航点 | Line + Circle/Symbol 图层 | `Waypoint` |
| 返航航线 | Line 图层（虚线） | 状态机 RTH 计算 |
| 飞行回放 | 同航迹线，按时间窗口过滤 | 历史记录 |

### 7.3 数据流

```
定位回调 → FlightTrackSink(攒批) → Room(批量写)
                                      │
                          MapController.updateTrack(增量 GeoJSON)
                                      │
                            MapLibre 重新渲染对应图层
```

- **增量更新**：飞行中只把新增点追加到 GeoJSON，不全量重建，保证 1Hz 定位下地图不卡。
- **回放**：按时间窗口（`WHERE timestamp BETWEEN a AND b`）分段加载，配合 `Paging`。

### 7.4 离线瓦片

- 用 MapLibre `OfflineManager` 预下载目标区域瓦片，存本地 MBTiles/缓存。
- 后台任务（WorkManager）负责「规划航线区域 → 下载 → 校验」流程（见 §8）。

---

## 8. 后台任务管理

### 8.1 分层策略

| 场景 | 方案 | 理由 |
|------|------|------|
| 飞行中持续定位 + 写航迹 | **前台服务**（`ForegroundService`，type=`location`） | 保证飞行全程不被杀 |
| 音频播报/录音 | Media3 `MediaSessionService` | 媒体场景官方方案 |
| 瓦片预下载 / 数据清理 / 定期同步 | **WorkManager**（周期/约束） | 系统调度、可重试 |
| 崩溃后状态恢复 | 启动时读 DataStore 快照 + 重连前台服务 | 见 §6 |

### 8.2 前台服务设计（飞行核心）

- `FlightTrackingService`：持有 `FlightStateMachine`、定位、航迹写入。
- 通知：常驻通知展示「飞行时长/里程/状态」，点击深链回 Map/Flight 页。
- 电量/网络变化不中断；定位 provider 用 FusedLocationProvider，精度按飞行状态切换（Armed→高精度）。

### 8.3 WorkManager 任务

| Worker | 类型 | 约束 |
|--------|------|------|
| `TilePrefetchWorker` | 一次性/周期 | 网络未计量 + 充电 |
| `FlightArchiveWorker` | 一次性 | 飞行结束触发归档/压缩 |
| `CleanupWorker` | 周期 | 清理 N 天前临时数据 |

---

## 9. 权限管理

### 9.1 权限清单

| 权限 | 类型 | 用途 | 说明 |
|------|------|------|------|
| `INTERNET` / `ACCESS_NETWORK_STATE` | normal | 地图瓦片 | 安装即得 |
| `ACCESS_FINE_LOCATION` / `COARSE` | runtime | 定位 | 运行时申请 |
| `ACCESS_BACKGROUND_LOCATION` | runtime | 后台定位 | 单独申请（Android 10+） |
| `FOREGROUND_SERVICE` | normal | 前台服务 | — |
| `FOREGROUND_SERVICE_LOCATION` | normal | 位置型前台服务 | Android 14+ 必须声明 |
| `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | normal | 音频服务 | Android 14+ |
| `POST_NOTIFICATIONS` | runtime | 常驻通知 | Android 13+ |
| `RECORD_AUDIO` | runtime | 录音（可选） | 仅需要录音时 |

### 9.2 申请流程

- 用官方 `ActivityResultContracts.RequestPermission` / `RequestMultiplePermissions`。
- **渐进式**：进地图页先申请精确定位；用户点「开始飞行」且要后台记录时，再申请 `ACCESS_BACKGROUND_LOCATION`（并解释用途）。
- **权限依赖 UI**：被拒时显示「为什么需要 + 去设置」引导；永久拒绝后跳系统设置页。
- 前台服务在 Android 14+ 必须声明正确 `foregroundServiceType`，否则启动即崩，权限与 type 一起配置。

---

## 10. 异常处理

### 10.1 错误模型（core/common）

```kotlin
sealed class AppError(open val message: String) {
    data class Db(val cause: Throwable) : AppError("database error")
    data class Location(val code: LocationErrorCode) : AppError("location error")
    data class Map(val reason: MapError) : AppError("map error")
    data class Media(val reason: MediaError) : AppError("media error")
    data class Permission(val denied: List<String>) : AppError("permission denied")
    data object Unknown : AppError("unknown")
}
```

### 10.2 处理约定

1. **Repository 边界捕获**：所有 DataSource 异常在 Repository 层转为 `Result.Error(AppError)`，**绝不让异常穿透到 UI**。
2. **Flow 内用 `catch` 算子**：`flow.catch { emit(Result.Error(...)) }`。
3. **全局兜底**：`CoroutineExceptionHandler` + `Thread.setDefaultUncaughtExceptionHandler` 记录未捕获异常（可选接入崩溃上报）。
4. **UI 分层降级**：地图加载失败显示占位 + 重试；定位失败降级到 `COARSE`；飞行状态机异常走 `Aborted` 并告警（不静默）。
5. **日志**：统一 `Timber`，release 裁剪敏感信息，不打印航迹原始坐标日志（隐私）。

---

## 11. 测试架构

### 11.1 测试金字塔

```
        UI 测试（少量关键路径，Compose Test）
       ┌──────────────────────────┐
       │ 集成测试：Room DAO、状态机+Repository │
      ┌┴──────────────────────────┴┐
      │ 单元测试：状态机、UseCase、Repository(fake) │ ← 主体，纯 JVM
     └──────────────────────────────┘
```

### 11.2 分层与工具

| 层 | 工具 | 覆盖点 |
|----|------|--------|
| 单元 | JUnit4 + `kotlinx-coroutines-test` + Turbine + MockK | 状态机全转移、UseCase、Repository（fake DAO） |
| 集成 | Room in-memory / Robolectric | DAO 查询、迁移、DataStore |
| UI | Compose Test (`createComposeRule`) | 关键页面交互、权限拒绝态 |

### 11.3 CI 策略

- **Robolectric** 在 JVM 上跑 Room/Compose 相关测试，避免 CI 起模拟器（快、稳）。
- 关键 UI 冒烟测试用 `reactivecircus/android-emulator-runner` 起模拟器（慢，仅跑少量）。
- 状态机测试是核心资产：穷举「所有状态 × 所有事件」的转移表，保证非法转移被拒绝、合法转移副作用正确。

```kotlin
// 状态机测试示例
@Test fun `armed takeoff goes airborne after altitude`() = runTest {
    val sm = FlightStateMachine(fakePersistence)
    sm.dispatch(StartPreflight); sm.dispatch(PassChecks)
    sm.dispatch(Takeoff); sm.dispatch(ReachAltitude)
    assertEquals(Airborne(CRUISE), sm.state.value)
}
```

---

## 12. GitHub 自动构建流程

### 12.1 整体链路

```
手机端 Harness：写代码 → git add/commit → git push origin main
                        │
GitHub Actions（x86_64 runner）：
  checkout → setup-java 17 → setup-android → gradlew build → 产物 APK
                        │
回传：下载 debug/release APK → 放到手机 /sdcard/Download/DSH-Go/ 安装
```

### 12.2 Workflow 设计（`.github/workflows/build.yml`）

```yaml
name: Build ALeft
on:
  push: { branches: [main] }
  pull_request:
  workflow_dispatch:
  tags: ['v*']                # 打 tag 触发 release 构建

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: '17' }

      - uses: android-actions/setup-android@v3   # 装 compileSdk 35 + build-tools

      - uses: gradle/actions/setup-gradle@v4     # Gradle 缓存加速

      - name: Unit tests
        run: ./gradlew testDebugUnitTest lintDebug

      - name: Build debug APK
        run: ./gradlew assembleDebug

      - name: Build release APK (tag only)
        if: startsWith(github.ref, 'refs/tags/')
        env:
          KEYSTORE_B64: ${{ secrets.KEYSTORE_B64 }}
          KEYSTORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
          KEY_ALIAS: ${{ secrets.KEY_ALIAS }}
          KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
        run: ./gradlew assembleRelease

      - uses: actions/upload-artifact@v4
        with:
          name: aleft-apks
          path: app/build/outputs/apk/**/*.apk
```

### 12.3 签名与版本化

- **debug**：用默认 debug keystore，直接出包，适合内测。
- **release**：keystore 用 `base64` 存 GitHub Secrets，CI 里解码为文件；`key.properties` 不提交仓库。
- **版本号**：`versionCode` 用 Git 提交数或 tag 自动递增；`versionName` 取 tag（如 `v0.1.0`）。

### 12.4 关键文件（必须入库，保证云端可复现）

- `gradlew` / `gradlew.bat` / `gradle/wrapper/*`（Gradle Wrapper 锁版本）。
- `gradle/libs.versions.toml`（版本目录）。
- `.github/workflows/build.yml`。

---

## 13. 可实施性检查

### 13.1 结论

**架构可实施。** 但有一个硬约束：**编译必须在云端完成**，本机（手机端 Harness，aarch64）无法本地构建（无 JDK/SDK/Gradle，且官方 build-tools 无 aarch64 版）。

### 13.2 实施可行性核对表

| 项 | 是否可行 | 依据/风险 |
|----|----------|-----------|
| 版本矩阵 | ✅ | AGP 8.7.3+Gradle 8.11.1+JDK17+Kotlin2.1.20+KSP2.1.20-1.0.31 相互兼容；Room/Hilt 走 KSP |
| 云端构建 | ✅ | ubuntu-latest(x86_64) 有 JDK17、可装 SDK，网络可达 Maven Central/google() |
| MapLibre | ✅ | 11.11.0 在 Maven Central，无鉴权，minSdk 26 满足 |
| 多模块 | ✅ | 依赖方向单向，core 可 JVM 单测 |
| 状态机可测 | ✅ | 纯 Kotlin，穷举转移表 |
| 本地开发闭环 | ✅ | 手机可写代码+push；产物回传到 `/sdcard/Download/DSH-Go/` |

### 13.3 已知风险与待确认项

1. **产品域待确认**：ALeft 的确切功能（§0.1 为假设）。若功能差异大，feature 内容与状态机语义需调整，但模块/分层不变。
2. **版本升级**：Kotlin 2.4.x/2.5.0、AGP 9.x 已发布但未纳入基线；升级前按 §1.4 官方表重核（AGP 9 移除了内置 Kotlin 支持，需显式应用 `org.jetbrains.kotlin.android` 插件）。
3. **后台定位**：Android 14+ 前台服务类型、后台定位权限限制较严，需真机实测（华为/小米等国产 ROM 有额外后台限制）。
4. **地图离线包体积**：瓦片预下载需控制配额，避免 APK/存储膨胀。
5. **CI 首次绿**：最终以「首次 Actions 构建成功」为架构落地的验收标准；本机无法替代此验证。

---

## 附录：落地顺序建议

1. 建仓库骨架 + Gradle Wrapper + 版本目录 + 最简 `app`（CI 先绿）。
2. 搭 `core:model` / `core:common` / `core:designsystem`。
3. 搭 `core:database` + `core:datastore`，写迁移与 DAO 测试。
4. 实现 `core:flight` 状态机 + 穷举测试（核心资产）。
5. 接 `core:location` + `core:map`，跑通实时航迹。
6. 接 `core:media` 播报，补前台服务与权限流程。
7. feature 页组装 + 导航 + 关键 UI 测试。
8. release 签名 + tag 触发发布。
