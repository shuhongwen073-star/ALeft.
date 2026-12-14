package com.aleft.app.core.data.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aleft.app.core.data.TestAirports
import com.aleft.app.core.data.db.ALeftDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AirportDaoTest {

    private lateinit var db: ALeftDatabase
    private lateinit var dao: AirportDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, ALeftDatabase::class.java).build()
        dao = db.airportDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun search_by_iata_code() = runBlocking {
        dao.insertAll(TestAirports.list)
        val results = dao.search("pvg", 10)
        assertEquals(1, results.size)
        assertEquals("ZSPD", results.first().icaoCode)
    }

    @Test
    fun search_by_name() = runBlocking {
        dao.insertAll(TestAirports.list)
        val results = dao.search("heathrow", 10)
        assertEquals("LHR", results.first().iataCode)
    }

    @Test
    fun by_iata_and_icao() = runBlocking {
        dao.insertAll(TestAirports.list)
        assertNotNull(dao.byIata("JFK"))
        assertEquals("KJFK", dao.byIata("JFK")?.icaoCode)
        assertEquals("LHR", dao.byIcao("EGLL")?.iataCode)
        assertNull(dao.byIata("XXX"))
    }

    @Test
    fun country_filter_and_list() = runBlocking {
        dao.insertAll(TestAirports.list)
        val cn = dao.byCountry("CN")
        assertEquals(2, cn.size)
        assertTrue(cn.all { it.isoCountry == "CN" })

        val countries = dao.countries()
        assertTrue(countries.contains("JP"))
        assertTrue(countries.contains("CN"))
    }

    @Test
    fun favorite_toggle() = runBlocking {
        dao.insertAll(TestAirports.list)
        val pvg = dao.byIata("PVG")!!
        dao.setFavorite(pvg.id, true)

        val favorites = dao.observeFavorites().first()
        assertEquals(1, favorites.size)
        assertEquals("PVG", favorites.first().iataCode)
    }

    @Test
    fun visited_mark() = runBlocking {
        dao.insertAll(TestAirports.list)
        val jfk = dao.byIata("JFK")!!
        dao.setVisitedAt(jfk.id, 123456L)

        val visited = dao.observeVisited().first()
        assertEquals("JFK", visited.first().iataCode)
        assertEquals(123456L, visited.first().visitedAt)
    }

    @Test
    fun count_matches_inserted() = runBlocking {
        dao.insertAll(TestAirports.list)
        assertEquals(TestAirports.list.size, dao.count())
    }
}
