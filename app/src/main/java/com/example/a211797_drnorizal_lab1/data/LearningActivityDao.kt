
package com.example.a211797_drnorizal_lab1.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningActivityDao {

    // INSERT NEW ACTIVITY
    @Insert
    suspend fun insert(activity: LearningActivityEntity)

    // RETRIEVE ALL ACTIVITIES
    @Query("SELECT * FROM learning_activities ORDER BY id DESC")
    fun getAll(): Flow<List<LearningActivityEntity>>

    // DELETE ACTIVITY
    @Delete
    suspend fun delete(activity: LearningActivityEntity)

    // UPDATE ACTIVITY
    @Update
    suspend fun update(activity: LearningActivityEntity)

}


