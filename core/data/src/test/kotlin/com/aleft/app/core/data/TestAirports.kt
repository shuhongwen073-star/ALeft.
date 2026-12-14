package com.aleft.app.core.data

import com.aleft.app.core.data.db.AirportEntity

/**
 * 测试夹具：真实机场数据（来源 OurAirports 2026-12-14 快照，已核对 IATA/ICAO/坐标）。
 * id 为测试用序号，非 OurAirports 内部 id。
 */
object TestAirports {

    val list: List<AirportEntity> = listOf(
        AirportEntity(1, "ZSPD", "large_airport", "Shanghai Pudong International Airport", 31.1434, 121.805, 13, "AS", "CN", "CN-SH", "Shanghai (Pudong)", true, "ZSPD", "PVG", "ZSPD", null),
        AirportEntity(2, "KJFK", "large_airport", "John F. Kennedy International Airport", 40.639447, -73.779317, 13, "NA", "US", "US-NY", "New York", true, "KJFK", "JFK", "KJFK", null),
        AirportEntity(3, "EGLL", "large_airport", "London Heathrow Airport", 51.470748, -0.459909, 83, "EU", "GB", "GB-ENG", "London", true, "EGLL", "LHR", "EGLL", null),
        AirportEntity(4, "RJTT", "large_airport", "Tokyo Haneda International Airport", 35.549678, 139.786958, 21, "AS", "JP", "JP-13", "Tokyo", true, "RJTT", "HND", "RJTT", null),
        AirportEntity(5, "RJAA", "large_airport", "Narita International Airport", 35.7647, 140.3864, 141, "AS", "JP", "JP-12", "Tokyo", true, "RJAA", "NRT", "RJAA", null),
        AirportEntity(6, "WSSS", "large_airport", "Singapore Changi Airport", 1.3644, 103.9915, 22, "AS", "SG", "SG-04", "Singapore", true, "WSSS", "SIN", "WSSS", null),
        AirportEntity(7, "ZBAA", "large_airport", "Beijing Capital International Airport", 40.0799, 116.6031, 116, "AS", "CN", "CN-BJ", "Beijing", true, "ZBAA", "PEK", "ZBAA", null),
        AirportEntity(8, "OMDB", "large_airport", "Dubai International Airport", 25.2532, 55.3657, 62, "AS", "AE", "AE-DU", "Dubai", true, "OMDB", "DXB", "OMDB", null),
    )
}
