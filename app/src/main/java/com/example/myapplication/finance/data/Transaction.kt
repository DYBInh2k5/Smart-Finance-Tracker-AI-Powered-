package com.example.myapplication.finance.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val body: String,
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "Chưa phân loại"
)
