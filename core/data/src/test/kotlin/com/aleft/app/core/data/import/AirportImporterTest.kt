package com.aleft.app.core.data.import

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aleft.app.core.data.TestAirports
import com.aleft.app.core.data.db.ALeftDatabase
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.StringReader

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AirportImporterTest {

    private lateinit var db: ALeftDatabase
    private lateinit var importer: AirportImporter

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ALeftDatabase::class.java).build()
        importer = AirportImporter(db.airportDao(), db.dataMetaDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun import_records_and_write_meta() = runBlocking {
        val csv = """
            id,ident,type,name,latitude_deg,longitude_deg,elevation_ft,continent,iso_country,iso_region,municipality,scheduled_service,icao_code,iata_code,gps_code,local_code
            1,ZSPD,large_airport,Shanghai Pudong International Airport,31.1434,121.805,13,AS,CN,CN-SH,Shanghai,yes,ZSPD,PVG,ZSPD,
            2,EGLL,large_airport,London Heathrow Airport,51.470748,-0.459909,83,EU,GB,GB-ENG,London,yes,EGLL,LHR,EGLL,
        """.trimIndent()

        val result = importer.import(StringReader(csv))

        assertEquals(2, result.count)
        assertEquals(2, db.airportDao().count())

        val meta = importer.currentMeta()
        assertNotNull(meta)
        assertEquals(OurAirports.SOURCE_NAME, meta?.source)
        assertEquals(OurAirports.LICENSE_NAME, meta?.license)
        assertEquals(OurAirports.DATA_VERSION, meta?.dataVersion)
        assertEquals(2, meta?.recordCount)
        assertTrue(meta!!.importedAt > 0)
    }

    @Test
    fun reimport_is_idempotent() = runBlocking {
        importer.import(TestAirports.list)
        importer.import(TestAirports.list)

        assertEquals(TestAirports.list.size, db.airportDao().count())
    }

    @Test
    fun needsUpdate_when_no_meta() = runBlocking {
        assertTrue(importer.needsUpdate())
    }

    @Test
    fun no_update_needed_after_import() = runBlocking {
        importer.import(TestAirports.list)
        assertEquals(false, importer.needsUpdate())
    }
}
