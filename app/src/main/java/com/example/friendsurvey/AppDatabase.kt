package com.example.friendsurvey

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.friendsurvey.data.AnswerDao
import com.example.friendsurvey.data.UserDao

@Database(entities = [Survey::class, Question::class, Option::class, User::class, Answer::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun surveyDao(): SurveyDao
    abstract fun userDao(): UserDao
    abstract fun answerDao(): AnswerDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "friend_survey_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}