package com.example.friendsurvey

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "surveys")
data class Survey(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val userId: Long
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val surveyId: Long
)

@Entity(tableName = "options")
data class Option(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val questionId: Long
)

data class QuestionWithOptions(
    @Embedded val question: Question,
    @Relation(
        parentColumn = "id",
        entityColumn = "questionId"
    )
    val options: List<Option>
)

data class SurveyWithQuestions(
    @Embedded val survey: Survey,
    @Relation(
        entity = Question::class,
        parentColumn = "id",
        entityColumn = "surveyId"
    )
    val questions: List<QuestionWithOptions>
)
