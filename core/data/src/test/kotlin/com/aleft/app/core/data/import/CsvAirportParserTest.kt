package com.aleft.app.core.data.import

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.StringReader

class CsvAirportParserTest {

    @Test
    fun `parseLine handles quoted field with comma`() {
        val line = "6523,\"Total RF, Heliport\",\"US\",\"40.1\""
        assertEquals(listOf("6523", "Total RF, Heliport", "US", "40.1"), CsvAirportParser.parseLine(line))
    }

    @Test
    fun `parseLine handles escaped quotes`() {
        val line = "1,\"He said \"\"hi\"\"\",\"x\""
        assertEquals(listOf("1", "He said \"hi\"", "x"), CsvAirportParser.parseLine(line))
    }

    @Test
    fun `parse maps fields by header name`() {
        val csv = """
            id,ident,type,name,latitude_deg,longitude_deg,elevation_ft,continent,iso_country,iso_region,municipality,scheduled_service,icao_code,iata_code,gps_code,local_code
            1,ZSPD,large_airport,Shanghai Pudong International Airport,31.1434,121.805,13,AS,CN,CN-SH,Shanghai,yes,ZSPD,PVG,ZSPD,
        """.trimIndent()

        val airports = CsvAirportParser.parse(StringReader(csv))

        assertEquals(1, airports.size)
        val a = airports.first()
        assertEquals("PVG", a.iataCode)
        assertEquals("ZSPD", a.icaoCode)
        assertEquals("Shanghai Pudong International Airport", a.name)
        assertEquals("Shanghai", a.municipality)
        assertEquals("CN", a.isoCountry)
        assertEquals(31.1434, a.latitudeDeg, 0.0001)
        assertEquals(121.805, a.longitudeDeg, 0.0001)
        assertEquals("large_airport", a.type)
        assertEquals(true, a.scheduledService)
    }

    @Test
    fun `empty iata and elevation become null`() {
        val csv = """
            id,ident,type,name,latitude_deg,longitude_deg,elevation_ft,continent,iso_country,iso_region,municipality,scheduled_service,icao_code,iata_code,gps_code,local_code
            2,EGLL,large_airport,London Heathrow Airport,51.470748,-0.459909,,EU,GB,GB-ENG,London,yes,EGLL,,EGLL,
        """.trimIndent()

        val airports = CsvAirportParser.parse(StringReader(csv))

        val a = airports.first()
        assertEquals(null, a.iataCode)
        assertEquals(null, a.elevationFt)
        assertEquals("EGLL", a.icaoCode)
    }

    @Test
    fun `parse skips rows without id`() {
        val csv = """
            id,ident,type,name,latitude_deg,longitude_deg,elevation_ft,continent,iso_country,iso_region,municipality,scheduled_service,icao_code,iata_code,gps_code,local_code
            ,ZSPD,large_airport,X,1.0,1.0,,,,CN,,,,,,
        """.trimIndent()

        assertEquals(0, CsvAirportParser.parse(StringReader(csv)).size)
    }
}
