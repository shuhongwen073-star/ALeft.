package com.aleft.app.core.data.ingest

import com.aleft.app.core.data.db.AirportEntity
import java.io.Reader

/**
 * OurAirports CSV 解析器（RFC 4180 风格，支持引号包裹与转义引号）。
 * 按表头名称映射列，兼容官方 airports.csv 与精简后的资产文件。
 */
object CsvAirportParser {

    fun parse(reader: Reader): List<AirportEntity> {
        val lines = reader.readLines()
        if (lines.isEmpty()) return emptyList()

        val header = parseLine(lines.first())
        val col = header.withIndex().associate { (i, name) -> name.trim().trim('"') to i }

        return lines.drop(1)
            .asSequence()
            .filter { it.isNotBlank() }
            .map { parseRecord(parseLine(it), col) }
            .filterNotNull()
            .toList()
    }

    /** 解析单行 CSV 为字段列表，处理引号与 `""` 转义。 */
    fun parseLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                inQuotes && c == '"' && i + 1 < line.length && line[i + 1] == '"' -> {
                    sb.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(sb.toString())
                    sb.setLength(0)
                }
                else -> sb.append(c)
            }
            i++
        }
        result.add(sb.toString())
        return result
    }

    private fun parseRecord(fields: List<String>, col: Map<String, Int>): AirportEntity? {
        fun get(name: String): String? {
            val idx = col[name] ?: return null
            return fields.getOrNull(idx)?.trim()?.trim('"')?.takeIf { it.isNotEmpty() }
        }

        val id = get("id")?.toLongOrNull() ?: return null
        return AirportEntity(
            id = id,
            ident = get("ident") ?: "",
            type = get("type") ?: "",
            name = get("name") ?: "",
            latitudeDeg = get("latitude_deg")?.toDoubleOrNull() ?: 0.0,
            longitudeDeg = get("longitude_deg")?.toDoubleOrNull() ?: 0.0,
            elevationFt = get("elevation_ft")?.toIntOrNull(),
            continent = get("continent"),
            isoCountry = get("iso_country") ?: "",
            isoRegion = get("iso_region"),
            municipality = get("municipality"),
            scheduledService = get("scheduled_service")?.equals("yes", ignoreCase = true) ?: false,
            icaoCode = get("icao_code"),
            iataCode = get("iata_code"),
            gpsCode = get("gps_code"),
            localCode = get("local_code"),
        )
    }
}
