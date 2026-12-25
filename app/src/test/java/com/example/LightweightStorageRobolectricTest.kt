package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.JarvisDatabase
import com.example.data.LocalStorageManager
import com.example.data.repository.ConversationRepository
import com.example.service.ChatMessageItem
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class LightweightStorageRobolectricTest {

    @Test
    fun `storage caps stay strictly below 100 MB`() {
        assertTrue(LocalStorageManager.MAX_FIRESTORE_CACHE_BYTES <= 10L * 1024L * 1024L)
        assertTrue(LocalStorageManager.MAX_LOCAL_CACHE_BYTES <= 20L * 1024L * 1024L)
        assertTrue(LocalStorageManager.MAX_TOTAL_APP_DATA_BYTES < 100L * 1024L * 1024L)
        assertEquals(30, LocalStorageManager.MAX_LOCAL_CONVERSATIONS)
    }

    @Test
    fun `conversation repository trims Room history to rolling 30 message cap`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, JarvisDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = ConversationRepository(db.conversationDao())
            repeat(45) { idx ->
                repo.saveMessage(
                    ChatMessageItem(
                        role = if (idx % 2 == 0) "user" else "model",
                        text = "Prompt message #$idx",
                        timestamp = 1_000L + idx
                    )
                )
            }
            val saved = repo.getAllConversationsOnce()
            assertEquals(LocalStorageManager.MAX_LOCAL_CONVERSATIONS, saved.size)
            assertEquals("Prompt message #44", saved.last().text)
        } finally {
            db.close()
        }
    }

    @Test
    fun `clearLocalCache removes temp cache files and reports compact usage`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, JarvisDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val tempFile = File(context.cacheDir, "temp_bloat_sample.bin")
            tempFile.writeBytes(ByteArray(256 * 1024))
            assertTrue(tempFile.exists())

            val snapshot = LocalStorageManager.clearLocalCache(context, db)
            assertTrue(!tempFile.exists())
            assertTrue(snapshot.usageLabel.contains("MB max"))
            assertTrue(snapshot.totalBytes < LocalStorageManager.MAX_TOTAL_APP_DATA_BYTES)
        } finally {
            db.close()
        }
    }
}
