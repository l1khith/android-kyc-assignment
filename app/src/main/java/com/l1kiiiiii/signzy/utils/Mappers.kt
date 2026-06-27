package com.l1kiiiiii.signzy.utils

import com.l1kiiiiii.signzy.data.local.BankInfoEntity
import com.l1kiiiiii.signzy.data.local.CustomerEntity
import com.l1kiiiiii.signzy.data.remote.IfscResponse
import com.l1kiiiiii.signzy.domain.model.AccountType
import com.l1kiiiiii.signzy.domain.model.BankInfo
import com.l1kiiiiii.signzy.domain.model.Customer
import com.l1kiiiiii.signzy.domain.model.KycStatus

fun CustomerEntity.toDomain(): Customer {
    return Customer(
        id = id,
        name = name,
        avatarUrl = avatarUrl,
        email = email,
        phone = phone,
        birthDate = birthDate,
        address = address,
        nationality = nationality,
        iban = iban,
        currency = currency,
        balance = balance,
        ifscCode = ifscCode,
        accountType = AccountType.valueOf(accountType),
        kycStatus = KycStatus.valueOf(kycStatus),
        selfiePath = selfiePath
    )
}

fun Customer.toEntity(cachedAt: Long): CustomerEntity {
    return CustomerEntity(
        id = id,
        name = name,
        avatarUrl = avatarUrl,
        email = email,
        phone = phone,
        birthDate = birthDate,
        address = address,
        nationality = nationality,
        iban = iban,
        currency = currency,
        balance = balance,
        ifscCode = ifscCode,
        accountType = accountType.name,
        kycStatus = kycStatus.name,
        selfiePath = selfiePath,
        cachedAt = cachedAt
    )
}

fun BankInfoEntity.toDomain(): BankInfo {
    return BankInfo(
        bank = bank,
        branch = branch,
        city = city,
        state = state,
        address = address,
        ifscCode = ifscCode,
        cachedAt = cachedAt
    )
}

fun IfscResponse.toEntity(ifscCode: String, cachedAt: Long): BankInfoEntity {
    return BankInfoEntity(
        ifscCode = ifscCode,
        bank = bank,
        branch = branch,
        city = city,
        state = state,
        address = address,
        cachedAt = cachedAt
    )
}
