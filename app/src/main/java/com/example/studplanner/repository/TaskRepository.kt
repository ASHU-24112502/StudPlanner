package com.example.studplanner.repository

import android.util.Log
import com.example.studplanner.model.Task
import com.google.android.gms.tasks.Task as GmsTask
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class TaskRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val tasksCollection = firestore.collection("tasks")

    companion object {
        private const val TAG = "TaskRepository"
    }

    // Helper function to manually convert Task<T> into suspend result
    private suspend fun <T> GmsTask<T>.awaitManual(): T =
        suspendCancellableCoroutine { cont ->
            addOnSuccessListener { result -> cont.resume(result) }
            addOnFailureListener { e -> cont.resumeWithException(e) }
        }

    /**
     * Get all tasks for a user with real-time updates
     */
    fun getTasksRealtime(userId: String): Flow<Result<List<Task>>> = callbackFlow {
        Log.d(TAG, "Setting up real-time listener for user: $userId")

        val listener = tasksCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }

                val tasks = snapshot?.documents?.mapNotNull { document ->
                    try {
                        document.toObject(Task::class.java)?.copy(id = document.id)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing task", e)
                        null
                    }
                } ?: emptyList()

                trySend(Result.success(tasks))
            }

        awaitClose { listener.remove() }
    }

    /**
     * One-time fetch
     */
    suspend fun getTasks(userId: String): Result<List<Task>> {
        return try {
            Log.d(TAG, "Fetching tasks")

            val snapshot = tasksCollection
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .awaitManual()

            val tasks = snapshot.documents.mapNotNull {
                it.toObject(Task::class.java)?.copy(id = it.id)
            }

            Result.success(tasks)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Add task
     */
    suspend fun addTask(task: Task): Result<String> {
        return try {
            val doc = tasksCollection.add(task.toHashMap()).awaitManual()
            Result.success(doc.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update task
     */
    suspend fun updateTask(taskId: String, task: Task): Result<Unit> {
        return try {
            tasksCollection.document(taskId)
                .set(task.toHashMap())
                .awaitManual()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete task
     */
    suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            tasksCollection.document(taskId)
                .delete()
                .awaitManual()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Toggle completion
     */
    suspend fun toggleTaskCompleted(taskId: String, completed: Boolean): Result<Unit> {
        return try {
            tasksCollection.document(taskId)
                .update("completed", completed)
                .awaitManual()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get by ID
     */
    suspend fun getTaskById(taskId: String): Result<Task?> {
        return try {
            val doc = tasksCollection.document(taskId).get().awaitManual()
            Result.success(doc.toObject(Task::class.java)?.copy(id = doc.id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Delete all completed tasks
     */
    suspend fun deleteCompletedTasks(userId: String): Result<Int> {
        return try {
            val completed = tasksCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("completed", true)
                .get()
                .awaitManual()

            val batch = firestore.batch()
            completed.documents.forEach { batch.delete(it.reference) }
            batch.commit().awaitManual()

            Result.success(completed.size())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Incomplete
     */
    suspend fun getIncompleteTasks(userId: String): Result<List<Task>> {
        return try {
            val snapshot = tasksCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("completed", false)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .awaitManual()

            val tasks = snapshot.documents.mapNotNull {
                it.toObject(Task::class.java)?.copy(id = it.id)
            }

            Result.success(tasks)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Completed
     */
    suspend fun getCompletedTasks(userId: String): Result<List<Task>> {
        return try {
            val snapshot = tasksCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("completed", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .awaitManual()

            val tasks = snapshot.documents.mapNotNull {
                it.toObject(Task::class.java)?.copy(id = it.id)
            }

            Result.success(tasks)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
