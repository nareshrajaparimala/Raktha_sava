package com.raktaseva.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DonorResponse(
    val responseId: String,
    val requestId: String,
    val donorId: String,
    val donorName: String,
    val donorBloodGroup: String,
    val donorPhone: String,
    val status: ResponseStatus = ResponseStatus.PENDING,
    val respondedAt: Long = System.currentTimeMillis()
)

@Serializable
enum class ResponseStatus {
    PENDING, ACCEPTED, DECLINED
}
