package com.example.friendsurvey.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.friendsurvey.User

@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User)

    @Query("SELECT * FROM users WHERE login = :login LIMIT 1")
    suspend fun getUserByLogin(login: String): User?
}
