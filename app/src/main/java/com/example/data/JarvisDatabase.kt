package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.AdvancedModulesDao
import com.example.data.dao.AstraDao
import com.example.data.dao.ConversationDao
import com.example.data.dao.CustomCommandDao
import com.example.data.dao.FeedbackDao
import com.example.data.dao.NoteDao
import com.example.data.dao.PersonalMemoryDao
import com.example.data.dao.ReminderDao
import com.example.data.model.AstraDotActivityEntity
import com.example.data.model.AstraDotEntity
import com.example.data.model.AstraLongRunEntity
import com.example.data.model.AstraProjectEntity
import com.example.data.model.ConversationEntity
import com.example.data.model.CrmClientEntity
import com.example.data.model.CustomCommandEntity
import com.example.data.model.FeedbackEntity
import com.example.data.model.McpAuditLogEntity
import com.example.data.model.MeetingSessionEntity
import com.example.data.model.NoteEntity
import com.example.data.model.PersonalMemoryEntity
import com.example.data.model.PriceWatchOrderEntity
import com.example.data.model.ReminderEntity
import com.example.data.model.StudioDocumentEntity
import com.example.data.model.VideoSummaryEntity
import com.example.data.model.WebhookExecutionEntity
import com.example.data.model.WebhookWorkflowEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        NoteEntity::class,
        ReminderEntity::class,
        CustomCommandEntity::class,
        FeedbackEntity::class,
        ConversationEntity::class,
        PersonalMemoryEntity::class,
        McpAuditLogEntity::class,
        WebhookWorkflowEntity::class,
        WebhookExecutionEntity::class,
        CrmClientEntity::class,
        PriceWatchOrderEntity::class,
        StudioDocumentEntity::class,
        MeetingSessionEntity::class,
        VideoSummaryEntity::class,
        AstraDotEntity::class,
        AstraDotActivityEntity::class,
        AstraProjectEntity::class,
        AstraLongRunEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class JarvisDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun reminderDao(): ReminderDao
    abstract fun customCommandDao(): CustomCommandDao
    abstract fun feedbackDao(): FeedbackDao
    abstract fun conversationDao(): ConversationDao
    abstract fun personalMemoryDao(): PersonalMemoryDao
    abstract fun advancedModulesDao(): AdvancedModulesDao
    abstract fun astraDao(): AstraDao

    companion object {
        @Volatile
        private var INSTANCE: JarvisDatabase? = null

        fun getInstance(context: Context): JarvisDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JarvisDatabase::class.java,
                    "jarvis_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate default sample custom commands and notes
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)
                                database.customCommandDao().insertCommand(
                                    CustomCommandEntity(
                                        triggerPhrase = "open my website",
                                        targetUrl = "https://github.com",
                                        description = "Opens GitHub portfolio"
                                    )
                                )
                                database.customCommandDao().insertCommand(
                                    CustomCommandEntity(
                                        triggerPhrase = "open ai news",
                                        targetUrl = "https://news.google.com/search?q=artificial+intelligence",
                                        description = "Latest AI News"
                                    )
                                )
                                database.noteDao().insertNote(
                                    NoteEntity(content = "JARVIS system initialized and operational.")
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
