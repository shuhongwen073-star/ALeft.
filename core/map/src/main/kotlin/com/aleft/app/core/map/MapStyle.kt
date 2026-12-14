package com.aleft.app.core.map

/**
 * 地图主题（PRD/UI_DESIGN §3.20）。
 *
 * 底图瓦片来源：OpenStreetMap 标准瓦片（raster，无需 API Key）。
 * 许可：需标注 "© OpenStreetMap contributors"（ODbL）。
 * OSM 公共瓦片服务器并非无限制免费服务，正式发布应更换为自托管或授权瓦片源
 * （详见 docs/MAP_SERVICE.md）。
 */
enum class MapStyle(val displayName: String, val styleJson: String) {
    LIGHT("浅色", LIGHT_STYLE_JSON),
    DARK("深色", DARK_STYLE_JSON),
}

private const val LIGHT_STYLE_JSON = """
{
  "version": 8,
  "name": "ALeft Light",
  "sources": {
    "basemap": {
      "type": "raster",
      "tiles": ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
      "tileSize": 256,
      "attribution": "© OpenStreetMap contributors"
    }
  },
  "layers": [
    { "id": "basemap", "type": "raster", "source": "basemap" }
  ]
}
"""

private const val DARK_STYLE_JSON = """
{
  "version": 8,
  "name": "ALeft Dark",
  "sources": {
    "basemap": {
      "type": "raster",
      "tiles": ["https://tile.openstreetmap.org/{z}/{x}/{y}.png"],
      "tileSize": 256,
      "attribution": "© OpenStreetMap contributors"
    }
  },
  "layers": [
    {
      "id": "basemap",
      "type": "raster",
      "source": "basemap",
      "paint": {
        "raster-brightness-max": 0.7,
        "raster-contrast": 0.1,
        "raster-saturation": -0.4
      }
    }
  ]
}
"""
