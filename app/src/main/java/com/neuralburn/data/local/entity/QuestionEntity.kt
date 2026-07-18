package com.neuralburn.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = DatasetEntity::class,
            parentColumns = ["id"],
            childColumns = ["datasetId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("datasetId")],
)
data class QuestionEntity(
    @PrimaryKey val id: String,
    val datasetId: String,
    val text: String,
    val type: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val difficulty: String,
    val isTrick: Boolean,
    val logicType: String,
)
