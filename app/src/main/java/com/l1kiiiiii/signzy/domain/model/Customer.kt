package com.l1kiiiiii.signzy.domain.model

data class Customer(
    val id: Int,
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
    val accountType: AccountType,
    val kycStatus: KycStatus,
    val selfiePath: String?
)
