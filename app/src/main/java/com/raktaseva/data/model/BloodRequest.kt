package com.raktaseva.data.model

import kotlinx.serialization.Serializable

@Serializable
data class BloodRequest(
    val requestId: String,
    val requestedBy: String,
    val patientName: String,
    val bloodGroup: String,
    val unitsNeeded: Int = 1,
    val hospitalName: String,
    val hospitalLatitude: Double = 0.0,
    val hospitalLongitude: Double = 0.0,
    val urgency: UrgencyLevel = UrgencyLevel.NORMAL,
    val contactPhone: String,
    val notes: String = "",
    val status: RequestStatus = RequestStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 24 * 60 * 60 * 1000
)

@Serializable
enum class UrgencyLevel {
    CRITICAL, URGENT, NORMAL
}

@Serializable
enum class RequestStatus {
    ACTIVE, FULFILLED, EXPIRED, CANCELLED
}
