
package com.example.a211797_drnorizal_lab1.data

import kotlinx.coroutines.flow.Flow

class LearningActivityRepository(
    private val dao: LearningActivityDao
) {

    // GET ALL ACTIVITIES
    val allActivities: Flow<List<LearningActivityEntity>> =
        dao.getAll()

    // INSERT ACTIVITY
    suspend fun insert(activity: LearningActivityEntity) {
        dao.insert(activity)
    }

    // DELETE ACTIVITY
    suspend fun delete(activity: LearningActivityEntity) {
        dao.delete(activity)
    }

    // UPDATE ACTIVITY
    suspend fun update(activity: LearningActivityEntity) {
        dao.update(activity)
    }

}


