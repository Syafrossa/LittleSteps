package com.example.a211797_drnorizal_lab1.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learning_activities")
data class LearningActivityEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,

    val category: String,

    val description: String = "",

    // PROJECT 2 - CAPTURED PHOTO
    val photo: ByteArray? = null

)