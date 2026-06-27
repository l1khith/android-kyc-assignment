package com.l1kiiiiii.signzy.domain.model

data class BankInfo(
    val bank: String,
    val branch: String,
    val city: String,
    val state: String,
    val address: String,
    val ifscCode: String,
    val cachedAt: Long
)
