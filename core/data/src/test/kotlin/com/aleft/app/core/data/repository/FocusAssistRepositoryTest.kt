package com.aleft.app.core.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.aleft.app.core.data.db.ALeftDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class FocusAssistRepositoryTest {

    private lateinit var db: ALeftDatabase
    private lateinit var repo: FocusAssistRepository

    @Before
    fun setup() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, ALeftDatabase::class.java).build()
        repo = FocusAssistRepository(db.interruptionDao())
    }

    @After
    fun teardown() = db.close()

    @Test
    fun `record and query interruptions`() = runBlocking {
        repo.recordInterruption("AL1", 1000L, 30L)
        repo.recordInterruption("AL1", 2000L, 45L)
        repo.recordInterruption("AL2", 3000L, 20L)

        assertEquals(3, repo.interruptionCount())
        assertEquals(30L + 45L + 20L, repo.totalInterruptionSeconds())
        val list = repo.observeInterruptions().first()
        assertEquals(3, list.size)
        assertEquals(3000L, list.first().timestamp) // 按时间倒序
    }

    @Test
    fun `clear interruptions`() = runBlocking {
        repo.recordInterruption("AL1", 1000L, 30L)
        repo.clearInterruptions()
        assertEquals(0, repo.interruptionCount())
    }
}
