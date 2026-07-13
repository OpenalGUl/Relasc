package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.PlannerEvent
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerDao {
    @Query("SELECT * FROM planner_events WHERE dateStr = :dateStr ORDER BY id ASC")
    fun getEventsByDate(dateStr: String): Flow<List<PlannerEvent>>

    @Query("SELECT * FROM planner_events ORDER BY dateStr ASC, id ASC")
    fun getAllEvents(): Flow<List<PlannerEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: PlannerEvent): Long

    @Query("UPDATE planner_events SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateEventCompletion(id: Int, isCompleted: Boolean)

    @Query("DELETE FROM planner_events WHERE id = :id")
    suspend fun deleteEventById(id: Int)
}
