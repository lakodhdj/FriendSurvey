package com.example.friendsurvey

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface SurveyDao {

    @Insert
    suspend fun insertSurvey(survey: Survey): Long

    @Insert
    suspend fun insertQuestions(questions: List<Question>): List<Long>

    @Insert
    suspend fun insertOptions(options: List<Option>)

    @Update
    suspend fun updateSurvey(survey: Survey)

    @Transaction
    @Query("SELECT * FROM surveys WHERE userId = :userId ORDER BY id DESC")
    suspend fun getSurveysForUser(userId: Long): List<SurveyWithQuestions>

    @Transaction
    @Query("SELECT * FROM surveys WHERE userId != :userId ORDER BY id DESC")
    suspend fun getOtherUsersSurveys(userId: Long): List<SurveyWithQuestions>

    @Transaction
    @Query("SELECT * FROM surveys WHERE id = :surveyId")
    suspend fun getSurveyById(surveyId: Long): SurveyWithQuestions?

    @Transaction
    suspend fun addSurveyWithQuestionsAndOptions(survey: Survey, questions: List<QuestionWithOptions>) {
        val surveyId = insertSurvey(survey)
        for (questionData in questions) {
            val question = questionData.question.copy(surveyId = surveyId)
            val questionId = insertQuestions(listOf(question)).first()
            val options = questionData.options.map { it.copy(questionId = questionId) }
            insertOptions(options)
        }
    }

    @Transaction
    suspend fun updateSurveyWithQuestionsAndOptions(survey: Survey, questions: List<QuestionWithOptions>) {
        updateSurvey(survey) // 1. Обновляем заголовок

        val questionIds = getQuestionIdsForSurvey(survey.id)
        if (questionIds.isNotEmpty()) {
            deleteOptionsByQuestionIds(questionIds) // 2. Удаляем старые варианты
        }
        deleteQuestionsBySurveyId(survey.id) // 3. Удаляем старые вопросы

        // 4. Вставляем новые вопросы и варианты
        for (questionData in questions) {
            val question = questionData.question.copy(surveyId = survey.id)
            val questionId = insertQuestions(listOf(question)).first()
            val options = questionData.options.map { it.copy(questionId = questionId) }
            insertOptions(options)
        }
    }

    @Query("SELECT id FROM questions WHERE surveyId = :surveyId")
    suspend fun getQuestionIdsForSurvey(surveyId: Long): List<Long>

    @Query("DELETE FROM questions WHERE surveyId = :surveyId")
    suspend fun deleteQuestionsBySurveyId(surveyId: Long)

    @Query("DELETE FROM options WHERE questionId IN (:questionIds)")
    suspend fun deleteOptionsByQuestionIds(questionIds: List<Long>)
}