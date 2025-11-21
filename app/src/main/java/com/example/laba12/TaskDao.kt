package com.example.laba12

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    // Список усіх завдань
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    // Завершені
    @Query("SELECT * FROM tasks WHERE is_completed = 1 ORDER BY id DESC")
    fun getCompletedTasks(): Flow<List<TaskEntity>>

    // Незавершені
    @Query("SELECT * FROM tasks WHERE is_completed = 0 ORDER BY id DESC")
    fun getUncompletedTasks(): Flow<List<TaskEntity>>

    // За категорією
    @Query("SELECT * FROM tasks WHERE category = :category ORDER BY id DESC")
    fun getTasksByCategory(category: String): Flow<List<TaskEntity>>

    // Отримати одне завдання по id
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: Int): TaskEntity?

    // Додавання
    @Insert
    suspend fun insertTask(task: TaskEntity)

    // Оновлення (помітити як виконане)
    @Update
    suspend fun updateTask(task: TaskEntity)

    // Видалення по об'єкту
    @Delete
    suspend fun deleteTask(task: TaskEntity)

    // Видалення по id
    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Int)
}