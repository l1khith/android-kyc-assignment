package com.l1kiiiiii.signzy.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bank_info")
data class BankInfoEntity(
    @PrimaryKey val ifscCode: String,
    val bank: String,
    val branch: String,
    val city: String,
    val state: String,
    val address: String,
    val cachedAt: Long
)
