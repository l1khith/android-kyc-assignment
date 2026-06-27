package com.l1kiiiiii.signzy.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class UserListResponse(
    val users: List<UserDto>
)

@Serializable
data class UserDto(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val maidenName: String = "",
    val age: Int = 0,
    val gender: String = "",
    val email: String,
    val phone: String,
    val birthDate: String,
    val image: String,
    val address: AddressDto,
    val bank: BankDto
)

@Serializable
data class AddressDto(
    val address: String,
    val city: String,
    val state: String,
    val stateCode: String = "",
    val postalCode: String = "",
    val country: String = ""
)

@Serializable
data class BankDto(
    val iban: String,
    val currency: String,
    val cardNumber: String = "",
    val cardType: String = ""
)
