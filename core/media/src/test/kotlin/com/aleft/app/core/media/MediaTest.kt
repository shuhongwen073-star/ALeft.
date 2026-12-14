package com.aleft.app.core.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaTest {

    @Test
    fun `six ambient sounds with distinct resources`() {
        val sounds = AmbientSound.entries
        assertEquals(6, sounds.size)
        val ids = sounds.map { it.rawResId }
        assertEquals(6, ids.toSet().size)
        assertTrue(ids.all { it != 0 })
    }

    @Test
    fun `boarding announcement contains flight and destination`() {
        val text = AnnouncementText.boarding("AL1214-08", "纽约")
        assertTrue(text.contains("AL1214-08"))
        assertTrue(text.contains("纽约"))
    }

    @Test
    fun `takeoff and landing announcements`() {
        assertTrue(AnnouncementText.takeoff("纽约").contains("纽约"))
        assertTrue(AnnouncementText.landing().contains("降落"))
    }

    @Test
    fun `remaining time announcement contains minutes`() {
        val text = AnnouncementText.remainingTime(5)
        assertTrue(text.contains("5"))
    }

    @Test
    fun `cruise and approaching`() {
        assertTrue(AnnouncementText.cruise().contains("巡航"))
        assertTrue(AnnouncementText.approaching("伦敦").contains("伦敦"))
    }
}
