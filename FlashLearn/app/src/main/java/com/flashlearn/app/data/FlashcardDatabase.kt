package com.flashlearn.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.RoomDatabase.Callback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Flashcard::class], version = 1, exportSchema = false)
abstract class FlashcardDatabase : RoomDatabase() {
    abstract fun flashcardDao(): FlashcardDao

    companion object {
        @Volatile private var INSTANCE: FlashcardDatabase? = null

        fun get(context: Context): FlashcardDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlashcardDatabase::class.java,
                    "flashlearn_database"
                ).addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = database.flashcardDao()
                                if (dao.count() == 0) {
                                    dao.insert(Flashcard(question = "What is an operating system?", answer = "System software that manages hardware and applications."))
                                    dao.insert(Flashcard(question = "What does CPU stand for?", answer = "Central Processing Unit."))
                                    dao.insert(Flashcard(question = "What is RAM?", answer = "Temporary memory used by running programs."))
                                }
                            }
                        }
                    }
                }).build().also { INSTANCE = it }
            }
    }
}
