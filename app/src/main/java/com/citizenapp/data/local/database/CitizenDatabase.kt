package com.citizenapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.citizenapp.data.local.dao.IssueDao
import com.citizenapp.data.local.dao.UserDao
import com.citizenapp.data.local.entity.Issue
import com.citizenapp.data.local.entity.User

@Database(
    entities = [User::class, Issue::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class CitizenDatabase : RoomDatabase() {
    
    abstract fun userDao(): UserDao
    abstract fun issueDao(): IssueDao
    
    companion object {
        @Volatile
        private var INSTANCE: CitizenDatabase? = null
        
        fun getDatabase(context: Context): CitizenDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CitizenDatabase::class.java,
                    "citizen_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
