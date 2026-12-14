package com.aleft.app.core.map

/**
 * 地图主题（PRD/UI_DESIGN §3.20）。
 *
 * 底图瓦片来源：CARTO Basemaps（raster）。许可：需标注
 * "© OpenStreetMap contributors © CARTO"，且受合理使用频率限制，
 * 非无限制免费服务（详见 docs/MAP_SERVICE.md）。正式发布应更换为自托管或授权瓦片源。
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
      "tiles": ["https://a.basemaps.cartocdn.com/light_all/{z}/{x}/{y}.png"],
      "tileSize": 256,
      "attribution": "© OpenStreetMap contributors © CARTO"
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
      "tiles": ["https://a.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}.png"],
      "tileSize": 256,
      "attribution": "© OpenStreetMap contributors © CARTO"
    }
  },
  "layers": [
    { "id": "basemap", "type": "raster", "source": "basemap" }
  ]
}
"""
