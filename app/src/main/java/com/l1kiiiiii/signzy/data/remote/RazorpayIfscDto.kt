package com.l1kiiiiii.signzy.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IfscResponse(
    @SerialName("BANK") val bank: String = "",
    @SerialName("BRANCH") val branch: String = "",
    @SerialName("CITY") val city: String = "",
    @SerialName("STATE") val state: String = "",
    @SerialName("ADDRESS") val address: String = "",
    @SerialName("CONTACT") val contact: String = "",
    @SerialName("UPI") val upi: Boolean = false,
    @SerialName("RTGS") val rtgs: Boolean = false,
    @SerialName("MICR") val micr: String = "",
    @SerialName("NEFT") val neft: Boolean = false,
    @SerialName("IMPS") val imps: Boolean = false,
    @SerialName("SWIFT") val swift: String = ""
)
