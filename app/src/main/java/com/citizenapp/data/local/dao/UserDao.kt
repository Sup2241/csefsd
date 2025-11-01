package com.citizenapp.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.citizenapp.data.local.entity.User

@Dao
interface UserDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
    
    @Update
    suspend fun updateUser(user: User)
    
    @Delete
    suspend fun deleteUser(user: User)
    
    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUserById(userId: String): User?
    
    @Query("SELECT * FROM users WHERE userId = :userId")
    fun getUserByIdLiveData(userId: String): LiveData<User?>
    
    @Query("SELECT * FROM users WHERE aadhaarNumber = :aadhaarNumber LIMIT 1")
    suspend fun getUserByAadhaar(aadhaarNumber: String): User?
    
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?
    
    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}
