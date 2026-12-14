# ALeft. 地图服务合规说明（MAP_SERVICE）

> 关联：`core:map`（MapLibre 封装）。本文记录地图瓦片服务的授权、缓存、请求频率与版权标注。

## 1. 地图引擎

- 引擎：[MapLibre Native（Android）](https://maplibre.org/)，`org.maplibre.gl:android-sdk:11.11.0`。
- MapLibre 为开源（BSD-2-Clause），无需商业授权，但仍需遵守其[版权与归属要求](https://maplibre.org/legal/)。

## 2. 底图瓦片来源与授权

当前底图使用 **CARTO Basemaps**（raster 瓦片，`basemaps.cartocdn.com`）：

| 主题 | 瓦片 URL 模板 |
|------|---------------|
| 浅色 | `https://a.basemaps.cartocdn.com/light_all/{z}/{x}/{y}.png` |
| 深色 | `https://a.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}.png` |

- **版权标注（必须）**：`© OpenStreetMap contributors © CARTO`，已写入样式 `sources.basemap.attribution`，MapLibre 会在地图角标展示（`isAttributionEnabled = true`）。
- 地图数据来自 OpenStreetMap（ODbL 许可），标注 `© OpenStreetMap contributors` 是强制义务。

## 3. ⚠️ 重要限制声明

**本应用不将 OpenStreetMap 公共瓦片服务器当作无限制免费服务。**

- CARTO Basemaps 为「免费 + 需署名 + 合理使用频率限制」的服务，**不是无限制免费**。
- 超出合理频率、或商用大规模部署，可能触发限流或需商用授权。
- **正式发布前必须**：更换为自托管瓦片服务，或取得提供商正式授权 / API Key，并评估配额与费用。

## 4. 缓存与请求频率

- MapLibre 默认启用**磁盘瓦片缓存**（按 LRU 淘汰），减少重复请求。
- 建议在应用初始化时限制缓存大小（避免占用过大存储），例如：

```kotlin
mapView.setOfflineRegionDefinition(null) // 仅示意；实际用 OfflineManager 控制离线包
// 或通过 Style/缓存策略限制瓦片请求并发与磁盘配额（正式接入时实现）
```

- 通过 MapLibre `OfflineManager` 可实现**离线区域预下载**（PRD §7.4），进一步降低线上请求频率，留待后续迭代接入。

## 5. 版权标注清单

| 对象 | 标注 |
|------|------|
| 地图数据 | © OpenStreetMap contributors |
| 瓦片服务 | © CARTO |
| 地图引擎 | MapLibre |

以上标注已内置在样式中并在角标展示；移除/隐藏角标视为违反授权。

## 6. 测试与验证

- 地理计算（大圆距离/插值/方位角）单元测试见 `core:common` 的 `GeoTest`（JVM 可测）。
- MapLibre 渲染与镜头交互需真机/模拟器验证（原生 GL，无法单元测试），命令见 CI。
- 航线用大圆折线（`greatCirclePolyline`，120 段）绘制，跨日期变更线不折返。
