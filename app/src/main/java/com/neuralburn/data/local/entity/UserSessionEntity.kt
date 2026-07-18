package com.neuralburn.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.neuralburn.data.local.json.QuestionResultJson

@Entity(
    tableName = "sessions",
    indices = [Index("timestamp"), Index("category")],
)
data class UserSessionEntity(
    @PrimaryKey val id: String,
    val datasetId: String,
    val category: String,
    val timestamp: Long,
    val totalScore: Int,
    val accuracy: Float,
    val timeTakenSeconds: Int,
    val highestCombo: Int,
    val difficultyLevel: String,
    val questionResults: List<QuestionResultJson>,
)
