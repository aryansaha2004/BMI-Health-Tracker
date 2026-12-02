package com.aryan.bmicalculator

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bmi_records")
data class BMIRecord(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val userId: Int,

    val name: String,
    val age: Int,
    val gender: String,
    val height: Double,
    val weight: Double,
    val bmi: Double,
    val category: String,
    val date: String
)