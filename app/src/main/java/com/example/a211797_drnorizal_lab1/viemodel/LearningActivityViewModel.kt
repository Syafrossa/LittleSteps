
package com.example.a211797_drnorizal_lab1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a211797_drnorizal_lab1.data.LearningActivityEntity
import com.example.a211797_drnorizal_lab1.data.LearningActivityRepository
import com.example.a211797_drnorizal_lab1.data.LittleStepsDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

class LearningActivityViewModel(
    application: Application
) : AndroidViewModel(application) {

    // =====================================
    // DATABASE AND REPOSITORY
    // =====================================

    private val database =
        LittleStepsDatabase.getDatabase(application)

    private val repository =
        LearningActivityRepository(
            database.learningActivityDao()
        )

    // =====================================
    // RETRIEVE ALL ACTIVITIES
    // =====================================

    val allActivities: StateFlow<List<LearningActivityEntity>> =
        repository.allActivities.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // =====================================
    // ADD ACTIVITY
    // =====================================

    fun addActivity(
        title: String,
        category: String,
        description: String
    ) {

        if (title.isBlank() || category.isBlank()) return

        val activity = LearningActivityEntity(
            title = title.trim(),
            category = category,
            description = description.trim()
        )

        viewModelScope.launch {
            repository.insert(activity)
        }
    }
    // PROJECT 2 - SAVE VOCABULARY WITH PHOTO
    fun saveVocabularyActivity(
        word: String,
        definition: String,
        bitmap: Bitmap,
        onResult: (Boolean) -> Unit
    ) {

        viewModelScope.launch {

            try {

                // CONVERT BITMAP INTO BYTE ARRAY
                val photoBytes = withContext(
                    Dispatchers.Default
                ) {

                    ByteArrayOutputStream().use { stream ->

                        check(
                            bitmap.compress(
                                Bitmap.CompressFormat.JPEG,
                                85,
                                stream
                            )
                        )

                        stream.toByteArray()
                    }
                }

                // CREATE LEARNING ACTIVITY
                val activity = LearningActivityEntity(

                    title = word.replaceFirstChar {
                        it.uppercase()
                    },

                    category = "Word Builder",

                    description = definition,

                    photo = photoBytes
                )

                // SAVE INTO ROOM DATABASE
                repository.insert(activity)

                onResult(true)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                onResult(false)
            }
        }
    }

    // =====================================
    // DELETE ACTIVITY
    // =====================================

    fun deleteActivity(
        activity: LearningActivityEntity
    ) {
        viewModelScope.launch {
            repository.delete(activity)
        }
    }

    // =====================================
    // UPDATE ACTIVITY
    // =====================================

    fun updateActivity(
        activity: LearningActivityEntity
    ) {
        viewModelScope.launch {
            repository.update(activity)
        }
    }
}


