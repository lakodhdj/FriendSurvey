// File path: C:/Users/User/AndroidStudioProjects/FriendSurvey/app/src/main/java/com/example/friendsurvey/DatabaseHelper.kt

// ИСПРАВЛЕНО: Правильное имя пакета
package com.example.friendsurvey

// ИСПРАВЛЕНО: Убраны дубликаты и лишние строки
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "FriendSurvey.db"
        // Версия 3 для пересоздания таблиц с новой структурой (добавление таблицы options)
        private const val DATABASE_VERSION = 3

        // Таблица пользователей
        const val TABLE_USERS = "users"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USER_USERNAME = "username"
        const val COLUMN_USER_PASSWORD = "password"

        // Таблица опросов
        const val TABLE_SURVEYS = "surveys"
        const val COLUMN_SURVEY_ID = "id"
        const val COLUMN_SURVEY_QUESTION = "question"
        const val COLUMN_SURVEY_USER_ID = "user_id"

        // Новая таблица для вариантов ответов
        const val TABLE_OPTIONS = "options"
        const val COLUMN_OPTION_ID = "id"
        const val COLUMN_OPTION_TEXT = "text"
        const val COLUMN_OPTION_SURVEY_ID = "survey_id" // Внешний ключ
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Создание таблицы пользователей
        val createUsersTable = ("CREATE TABLE $TABLE_USERS ("
                + "$COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COLUMN_USER_USERNAME TEXT UNIQUE,"
                + "$COLUMN_USER_PASSWORD TEXT)")
        db?.execSQL(createUsersTable)

        // Создание таблицы опросов
        val createSurveysTable = ("CREATE TABLE $TABLE_SURVEYS ("
                + "$COLUMN_SURVEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COLUMN_SURVEY_QUESTION TEXT,"
                + "$COLUMN_SURVEY_USER_ID INTEGER,"
                + "FOREIGN KEY($COLUMN_SURVEY_USER_ID) REFERENCES $TABLE_USERS($COLUMN_USER_ID))")
        db?.execSQL(createSurveysTable)

        // Создание новой таблицы options
        val createOptionsTable = ("CREATE TABLE $TABLE_OPTIONS ("
                + "$COLUMN_OPTION_ID INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "$COLUMN_OPTION_TEXT TEXT,"
                + "$COLUMN_OPTION_SURVEY_ID INTEGER,"
                + "FOREIGN KEY($COLUMN_OPTION_SURVEY_ID) REFERENCES $TABLE_SURVEYS($COLUMN_SURVEY_ID))")
        db?.execSQL(createOptionsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Простое решение для разработки: удаляем все таблицы и создаем их заново
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_OPTIONS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_SURVEYS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }
}
