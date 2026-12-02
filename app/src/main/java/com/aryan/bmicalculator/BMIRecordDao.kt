package com.aryan.bmicalculator

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BMIRecordDao {

    @Insert
    suspend fun insert(record: BMIRecord)

    @Query("""
        SELECT * FROM bmi_records
        WHERE userId = :userId
        ORDER BY id DESC
    """)
    suspend fun getRecordsByUser(userId: Int): List<BMIRecord>

    @Delete
    suspend fun delete(record: BMIRecord)

    @Query("""
        DELETE FROM bmi_records
        WHERE userId = :userId
    """)
    suspend fun deleteAllByUser(userId: Int)
}