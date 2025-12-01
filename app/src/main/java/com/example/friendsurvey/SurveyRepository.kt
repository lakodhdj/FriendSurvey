package com.example.friendsurvey

import android.content.Context

class SurveyRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val surveyDao = db.surveyDao()
    private val answerDao = db.answerDao()

    suspend fun addSurveyWithQuestionsAndOptions(survey: Survey, questions: List<QuestionWithOptions>) {
        surveyDao.addSurveyWithQuestionsAndOptions(survey, questions)
    }

    suspend fun getSurveysForUser(userId: Long): List<SurveyWithQuestions> {
        return surveyDao.getSurveysForUser(userId)
    }

    suspend fun getOtherUsersSurveys(userId: Long): List<SurveyWithQuestions> {
        return surveyDao.getOtherUsersSurveys(userId)
    }

    suspend fun getSurveyById(surveyId: Long): SurveyWithQuestions? {
        return surveyDao.getSurveyById(surveyId)
    }

    suspend fun getAnswersForSurvey(surveyId: Long): List<Answer> {
        return answerDao.getAnswersForSurvey(surveyId)
    }

    suspend fun updateSurveyWithQuestionsAndOptions(survey: Survey, questions: List<QuestionWithOptions>) {
        surveyDao.updateSurveyWithQuestionsAndOptions(survey, questions)
    }
}