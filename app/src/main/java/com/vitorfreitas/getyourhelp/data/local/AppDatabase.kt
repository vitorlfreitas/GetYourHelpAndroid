package com.vitorfreitas.getyourhelp.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

// The app's on-device database (SQLite through Room), stored in the file "getyourhelp.db" on the phone.
// Shared data lives in Firestore; this database holds data that belongs to this phone only.

/**
 * An unfinished "Post a task" form (table `task_drafts`). One draft per account ([ownerId] is the
 * key), so two people signing in on the same phone never see each other's draft. Enums are stored by
 * name, and the payment methods as names joined with commas ("CASH,BANK_TRANSFER").
 */
@Entity(tableName = "task_drafts")
data class TaskDraftEntity(
    @PrimaryKey val ownerId: String,
    val title: String,
    val description: String,
    val category: String,
    val location: String,
    val taskType: String,
    val amount: String,
    val paymentMethods: String,
    val scheduledAt: Long?,
    val savedAt: Long
)

@Dao
interface TaskDraftDao {
    @Query("SELECT * FROM task_drafts WHERE ownerId = :ownerId")
    suspend fun get(ownerId: String): TaskDraftEntity?

    /** Inserts the draft, or replaces the account's existing one. */
    @Upsert
    suspend fun upsert(draft: TaskDraftEntity)

    @Query("DELETE FROM task_drafts WHERE ownerId = :ownerId")
    suspend fun delete(ownerId: String)
}

/** Version 1. A change to a table needs a higher version and a migration, or existing users lose the data. */
@Database(entities = [TaskDraftEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDraftDao(): TaskDraftDao

    companion object {
        /** Room opens the file on the first query, on a background thread, so creating it here is cheap. */
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "getyourhelp.db").build()
    }
}
