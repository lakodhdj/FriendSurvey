package com.example.friendsurvey.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.friendsurvey.Answer

@Dao
interface AnswerDao {
    @Insert
    suspend fun insertAll(answers: List<Answer>)

    @Query("SELECT * FROM answers WHERE surveyId = :surveyId")
    suspend fun getAnswersForSurvey(surveyId: Long): List<Answer>
}
