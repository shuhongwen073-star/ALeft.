# ALeft. 机场数据库数据说明（AIRPORT_DATA）

> 关联：`core:data` 的 `AirportEntity` / `AirportDao` / `AirportRepository` / `AirportImporter`

## 1. 数据来源与许可

| 项 | 值 |
|----|----|
| 数据来源 | [OurAirports](https://ourairports.com/data/)（公开机场数据集） |
| 许可 | **Public Domain（公有领域）**，可自由使用、修改、再分发 |
| 许可说明 | 详见 OurAirports 数据页 https://ourairports.com/data/ |
| 本次快照 | 2026-12-14（下载日期，作为数据版本 `DATA_VERSION`） |

> 本项目**未编造任何机场数据**：所有机场字段（IATA/ICAO/名称/城市/国家/坐标/类型）均来自 OurAirports 公开数据，并经抽样核对（PVG=ZSPD、JFK=KJFK、LHR=EGLL、HND=RJTT 等坐标正确）。

## 2. 数据规模

- 原始 `airports.csv`：**86,516 条**记录（含 small_airport/heliport/closed 等全部类型）。
- 入库资产（`core/data/src/main/assets/airports.csv`）：过滤 **large_airport + medium_airport 且含 IATA/ICAO 代码** → **4,822 条**，覆盖 **236 个国家/地区**，其中 **4,571 条含 IATA 代码**。
- 过滤依据为 OurAirports 自身的 `type` 字段，非人为挑选，未改变任何字段值。

## 3. 字段映射（OurAirports CSV 列 → `AirportEntity`）

| OurAirports 列 | AirportEntity 字段 | 说明 |
|----------------|--------------------|------|
| id | id | OurAirports 内部 id（主键） |
| ident | ident | 标识符（ICAO 或本地代码） |
| type | type | 机场类型（large/medium/small_airport…） |
| name | name | 机场名称 |
| latitude_deg / longitude_deg | latitudeDeg / longitudeDeg | 地理坐标 |
| elevation_ft | elevationFt | 海拔（英尺，可空） |
| continent | continent | 大洲 |
| iso_country | isoCountry | 2 字母国家码 |
| iso_region | isoRegion | 州/省代码 |
| municipality | municipality | 城市 |
| scheduled_service | scheduledService | 是否有定期航班 |
| icao_code | icaoCode | ICAO 四字码（可空） |
| iata_code | iataCode | IATA 三字码（可空） |
| gps_code / local_code | gpsCode / localCode | GPS/本地代码 |

应用侧字段：`isFavorite`（收藏）、`visitedAt`（已访问时间）。

## 4. 数据导入与更新机制

1. 首次启动 / 版本变化时，`AirportImporter` 从 `AssetAirportDataSource`（`assets/airports.csv`）读取。
2. `CsvAirportParser` 按表头名称解析 → `List<AirportEntity>`。
3. `AirportImporter.import()`：`deleteAll()` → `insertAll(REPLACE)` → 写入 `data_meta`（来源/许可/版本/导入时间/条数）。
4. `needsUpdate()` 比对 `dataVersion`：版本变化即重导，幂等。
5. 元信息表 `data_meta` 记录：`source`、`sourceUrl`、`license`、`licenseUrl`、`dataVersion`、`importedAt`、`recordCount`。

## 5. 资产文件再生成

```bash
# 下载官方数据并过滤（在开发机执行）
python3 - <<'PY'
import csv
KEEP = ["id","ident","type","name","latitude_deg","longitude_deg","elevation_ft",
        "continent","iso_country","iso_region","municipality","scheduled_service",
        "icao_code","iata_code","gps_code","local_code"]
TYPES = {"large_airport","medium_airport"}
with open("airports_raw.csv", newline="", encoding="utf-8") as fin, \
     open("core/data/src/main/assets/airports.csv", "w", newline="", encoding="utf-8") as fout:
    r, w = csv.DictReader(fin), csv.DictWriter(fout, fieldnames=KEEP)
    w.writeheader()
    for row in r:
        if row["type"] in TYPES and (row["iata_code"] or row["icao_code"]):
            w.writerow({k: row.get(k, "") for k in KEEP})
PY
```

更新后需同步修改 `OurAirports.DATA_VERSION` 为新的快照日期。

## 6. 测试

- `CsvAirportParserTest`：CSV 引号/转义/表头映射/空值处理。
- `AirportDaoTest`（Robolectric + 内存库）：搜索（IATA/名称）、IATA/ICAO 查询、国家筛选、收藏、已访问、计数。
- `AirportImporterTest`（Robolectric）：导入 + 元信息写入、幂等重导、版本判断。

测试命令（云端 CI）：`./gradlew :core:data:testDebugUnitTest`
