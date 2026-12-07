package com.vitorfreitas.getyourhelp.data.local

import android.util.Log
import com.vitorfreitas.getyourhelp.data.PaymentMethod
import com.vitorfreitas.getyourhelp.data.TaskCategory
import com.vitorfreitas.getyourhelp.data.TaskType
import com.vitorfreitas.getyourhelp.validation.TaskInput
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

// GitHub URL: https://github.com/vitorlfreitas/GetYourHelpAndroid

/** A saved "Post a task" form and when it was last saved. */
data class TaskDraft(val input: TaskInput, val savedAt: Long)

/**
 * Keeps each account's unfinished "Post a task" form in the Room database, so it survives leaving
 * the screen, closing the app, or Android stopping the app in the background.
 *
 * Every read and write goes through one queue and runs in order, on [scope] (which lives as long as
 * the app). So a save started just before leaving the screen still finishes, and a draft deleted after
 * publishing is never brought back by an older save.
 */
class TaskDraftStore(private val dao: TaskDraftDao, scope: CoroutineScope) {
    private val queue = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (operation in queue) {
                try {
                    operation()
                } catch (e: Exception) {
                    // A draft is a convenience: if the disk write fails, the form still works
                    Log.w(TAG, "Draft operation failed", e)
                }
            }
        }
    }

    /** The account's draft, or null if there is none (or it can't be read). */
    suspend fun load(ownerId: String): TaskDraft? {
        val result = CompletableDeferred<TaskDraft?>()
        queue.trySend {
            result.complete(runCatching { dao.get(ownerId)?.toDraft() }.getOrNull())
        }
        return result.await()
    }

    /** Saves the form. An untouched form is not a draft, so it deletes the draft instead. */
    fun save(ownerId: String, input: TaskInput) {
        queue.trySend {
            if (input == TaskInput.Empty) dao.delete(ownerId) else dao.upsert(input.toEntity(ownerId))
        }
    }

    fun delete(ownerId: String) {
        queue.trySend { dao.delete(ownerId) }
    }

    private companion object {
        const val TAG = "TaskDraftStore"
    }
}

private fun TaskInput.toEntity(ownerId: String) = TaskDraftEntity(
    ownerId = ownerId,
    title = title,
    description = description,
    category = category.name,
    location = location,
    taskType = type.name,
    amount = amount,
    paymentMethods = paymentMethods.joinToString(",") { it.name },
    scheduledAt = scheduledAt,
    savedAt = System.currentTimeMillis()
)

/** Unknown names (e.g. from an older app version) fall back to the form's defaults. */
private fun TaskDraftEntity.toDraft() = TaskDraft(
    input = TaskInput(
        title = title,
        description = description,
        category = TaskCategory.entries.firstOrNull { it.name == category } ?: TaskInput.Empty.category,
        location = location,
        type = TaskType.entries.firstOrNull { it.name == taskType } ?: TaskInput.Empty.type,
        amount = amount,
        paymentMethods = paymentMethods.split(",").mapNotNull { name -> PaymentMethod.entries.firstOrNull { it.name == name } }.toSet(),
        scheduledAt = scheduledAt
    ),
    savedAt = savedAt
)
