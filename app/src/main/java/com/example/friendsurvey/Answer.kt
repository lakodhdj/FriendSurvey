package com.example.friendsurvey

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "answers")
data class Answer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surveyId: Long,
    val questionId: Long,
    val optionId: Long,
    val respondentId: Long // ID пользователя, который прошел опрос
)
