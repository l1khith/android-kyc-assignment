package com.l1kiiiiii.signzy.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val avatarUrl: String,
    val email: String,
    val phone: String,
    val birthDate: String,
    val address: String,
    val nationality: String,
    val iban: String,
    val currency: String,
    val balance: Double,
    val ifscCode: String,
    val accountType: String,
    val kycStatus: String,
    val selfiePath: String?,
    val cachedAt: Long
)
