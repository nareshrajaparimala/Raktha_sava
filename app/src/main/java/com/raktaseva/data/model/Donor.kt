package com.raktaseva.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Donor(
    val id: String,
    val userId: String,
    val name: String,
    val bloodGroup: String,
    val phone: String,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val lastDonationDate: Long = 0L,
    val isAvailable: Boolean = true,
    val isPhoneVisible: Boolean = false,
    val city: String = "",
    val age: Int = 0,
    val weight: Double = 0.0,
    val gender: String = "",
    val registeredAt: Long = System.currentTimeMillis()
)
