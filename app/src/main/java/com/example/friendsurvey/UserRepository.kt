package com.example.friendsurvey

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Репозиторий для управления данными пользователей через Room.
 */
class UserRepository(context: Context) {

    private val userDao = AppDatabase.getDatabase(context).userDao()

    suspend fun saveUser(login: String, pass: String) {
        withContext(Dispatchers.IO) {
            val newUser = User(login = login, pass = pass)
            userDao.insertUser(newUser)
        }
    }

    suspend fun findUserByUsername(login: String): User? {
        return withContext(Dispatchers.IO) {
            userDao.getUserByLogin(login)
        }
    }
}