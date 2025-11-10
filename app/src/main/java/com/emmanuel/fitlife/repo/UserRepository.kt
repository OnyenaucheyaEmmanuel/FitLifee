package com.emmanuel.fitlife.repo

import com.emmanuel.fitlife.data.local.dao.UserDao
import com.emmanuel.fitlife.data.local.entity.UserEntity
import com.emmanuel.fitlife.data.model.User
import com.emmanuel.fitlife.util.hash

class UserRepository(private val dao: UserDao) {

    suspend fun signup(email: String, password: String): Result<User> = try {
        val id = dao.insert(
            UserEntity(
                email = email,
                passwordHash = password.hash()
            )
        )
        Result.success(User(id = id, email = email))
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val user = dao.findByEmail(email)
                ?: return Result.failure(IllegalStateException("User not found"))

            if (user.passwordHash == password.hash()) {
                Result.success(User(id = user.id, email = user.email))
            } else {
                Result.failure(IllegalArgumentException("Incorrect password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
