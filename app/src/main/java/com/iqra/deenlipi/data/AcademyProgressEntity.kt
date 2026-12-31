package com.iqra.deenlipi.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "academy_progress",
    indices = [
        Index("unitId"),
        Index("isCompleted")
    ]
)
data class AcademyProgressEntity(
    @PrimaryKey
    val lessonId: String,
    val unitId: String,
    val isUnlocked: Boolean = false,
    val isCompleted: Boolean = false,
    val scorePercent: Int = 0,
    val xpEarned: Int = 0,
    val completedAtMillis: Long = 0L,
    val nextReviewAtMillis: Long = 0L,
    val repetitionsCount: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

