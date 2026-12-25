package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

data class AppStorageSnapshot(
    val cacheBytes: Long,
    val filesBytes: Long,
    val databaseBytes: Long,
    val totalBytes: Long,
    val limitBytes: Long = LocalStorageManager.MAX_TOTAL_APP_DATA_BYTES
) {
    val totalMb: Double get() = totalBytes / (1024.0 * 1024.0)
    val cacheMb: Double get() = cacheBytes / (1024.0 * 1024.0)
    val limitMb: Int get() = (limitBytes / (1024L * 1024L)).toInt()
    val usageLabel: String
        get() = String.format(Locale.US, "%.1f MB / %d MB max", totalMb, limitMb)
}

/**
 * Keeps on-device JARVIS storage strictly lightweight (well under 100 MB).
 * Prompts, notes, memories, and reminders are synced to Firebase Firestore cloud;
 * only a small recent rolling cache is kept on the phone for fast display.
 */
object LocalStorageManager {
    /** Hard cap for Firestore persistent disk cache (8 MB instead of default 100 MB). */
    const val MAX_FIRESTORE_CACHE_BYTES: Long = 8L * 1024L * 1024L

    /** Hard cap for app cacheDir / temporary media files (16 MB). */
    const val MAX_LOCAL_CACHE_BYTES: Long = 16L * 1024L * 1024L

    /** Overall local app data budget target (95 MB safety ceiling under 100 MB). */
    const val MAX_TOTAL_APP_DATA_BYTES: Long = 95L * 1024L * 1024L

    /** Maximum recent messages cached locally in Room (full history lives in Firebase cloud). */
    const val MAX_LOCAL_CONVERSATIONS: Int = 30

    /** Aggressive trim target when user manually clears local cache. */
    const val MANUAL_CLEAR_KEEP_CONVERSATIONS: Int = 15

    /** Remove disposable temp/cache files older than 3 days automatically. */
    private const val STALE_TEMP_FILE_AGE_MS: Long = 3L * 24L * 60L * 60L * 1000L

    fun measureStorage(context: Context): AppStorageSnapshot {
        val appContext = context.applicationContext
        val cacheBytes = dirSizeBytes(appContext.cacheDir) +
            dirSizeBytes(appContext.externalCacheDir) +
            dirSizeBytes(appContext.codeCacheDir)
        val dbDir = appContext.getDatabasePath("jarvis_database").parentFile
        val dbBytes = dirSizeBytes(dbDir)
        val filesBytes = dirSizeBytes(appContext.filesDir)
        val total = cacheBytes + dbBytes + filesBytes
        return AppStorageSnapshot(
            cacheBytes = cacheBytes,
            filesBytes = filesBytes,
            databaseBytes = dbBytes,
            totalBytes = total
        )
    }

    suspend fun enforceLightweightBudget(
        context: Context,
        database: JarvisDatabase
    ): AppStorageSnapshot = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext

        // 1. Keep Room conversation table strictly bounded (prompts are saved in Firebase Cloud).
        runCatching {
            database.conversationDao().trimToLast(MAX_LOCAL_CONVERSATIONS)
        }

        // 2. Purge stale temp files from cache directories.
        val now = System.currentTimeMillis()
        purgeStaleFiles(appContext.cacheDir, now - STALE_TEMP_FILE_AGE_MS)
        purgeStaleFiles(appContext.externalCacheDir, now - STALE_TEMP_FILE_AGE_MS)

        // 3. Enforce hard 16 MB cacheDir ceiling (oldest files removed first).
        trimDirectoryToMaxBytes(appContext.cacheDir, MAX_LOCAL_CACHE_BYTES)
        trimDirectoryToMaxBytes(appContext.externalCacheDir, 8L * 1024L * 1024L)

        // 4. If total app storage ever gets close to 95 MB, aggressively clear disposable cache.
        val afterTrim = measureStorage(appContext)
        if (afterTrim.totalBytes > (MAX_TOTAL_APP_DATA_BYTES * 0.85).toLong()) {
            deleteChildrenRecursively(appContext.cacheDir)
            deleteChildrenRecursively(appContext.externalCacheDir)
            runCatching {
                database.conversationDao().trimToLast(MANUAL_CLEAR_KEEP_CONVERSATIONS)
            }
            return@withContext measureStorage(appContext)
        }
        afterTrim
    }

    suspend fun clearLocalCache(
        context: Context,
        database: JarvisDatabase
    ): AppStorageSnapshot = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        deleteChildrenRecursively(appContext.cacheDir)
        deleteChildrenRecursively(appContext.externalCacheDir)
        deleteChildrenRecursively(appContext.codeCacheDir)
        runCatching {
            database.conversationDao().trimToLast(MANUAL_CLEAR_KEEP_CONVERSATIONS)
        }
        measureStorage(appContext)
    }

    private fun dirSizeBytes(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        var total = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) total += file.length()
        }
        return total
    }

    private fun purgeStaleFiles(dir: File?, cutoffTimeMs: Long) {
        if (dir == null || !dir.exists()) return
        runCatching {
            dir.walkBottomUp().forEach { file ->
                if (file != dir && file.isFile && file.lastModified() in 1 until cutoffTimeMs) {
                    file.delete()
                }
            }
        }
    }

    private fun trimDirectoryToMaxBytes(dir: File?, maxBytes: Long) {
        if (dir == null || !dir.exists()) return
        runCatching {
            val files = dir.walkTopDown()
                .filter { it.isFile }
                .sortedBy { it.lastModified() }
                .toList()
            var totalSize = files.sumOf { it.length() }
            for (file in files) {
                if (totalSize <= maxBytes) break
                val size = file.length()
                if (file.delete()) {
                    totalSize -= size
                }
            }
        }
    }

    private fun deleteChildrenRecursively(dir: File?) {
        if (dir == null || !dir.exists()) return
        runCatching {
            dir.listFiles()?.forEach { child ->
                child.deleteRecursively()
            }
        }
    }
}
