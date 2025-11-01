package com.citizenapp.data.local.database

import androidx.room.TypeConverter
import com.citizenapp.data.local.entity.IssueStatus

class Converters {
    
    @TypeConverter
    fun fromIssueStatus(status: IssueStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toIssueStatus(status: String): IssueStatus {
        return IssueStatus.valueOf(status)
    }
}
