package com.example.restotrack.Repository

import androidx.lifecycle.LiveData
import com.example.restotrack.data.Data.User
import com.example.restotrack.data.Data.UserDao

class UserRepository(private val userDao: UserDao) {
    val allUsers: LiveData<List<User>> = userDao.getAllUsers()

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    fun login(name: String, password: String): LiveData<User?> {
        return userDao.login(name, password)
    }

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
    }

    fun ownerExist(status: String): LiveData<User?> {
        return userDao.getUserStatus(status)
    }

    suspend fun getUserByName(name: String): User? {
        return userDao.getUserByName(name)
    }
}