package com.raktaseva.data.repository

import com.raktaseva.data.local.JsonFileManager
import com.raktaseva.data.model.BloodRequest
import com.raktaseva.data.model.DonorResponse
import com.raktaseva.data.model.RequestStatus
import com.raktaseva.data.model.ResponseStatus
import java.util.UUID

class BloodRequestRepository(private val jsonFileManager: JsonFileManager) {

    fun postRequest(request: BloodRequest): Result<BloodRequest> {
        val newRequest = request.copy(requestId = UUID.randomUUID().toString())
        jsonFileManager.addItem(JsonFileManager.BLOOD_REQUESTS_FILE, newRequest)
        return Result.success(newRequest)
    }

    fun getAllActiveRequests(): List<BloodRequest> {
        val requests = jsonFileManager.readList<BloodRequest>(JsonFileManager.BLOOD_REQUESTS_FILE)
        val now = System.currentTimeMillis()

        // Mark expired requests in storage
        var hasExpired = false
        val updated = requests.map { request ->
            if (request.status == RequestStatus.ACTIVE && request.expiresAt <= now) {
                hasExpired = true
                request.copy(status = RequestStatus.EXPIRED)
            } else {
                request
            }
        }
        if (hasExpired) {
            jsonFileManager.writeList(JsonFileManager.BLOOD_REQUESTS_FILE, updated)
        }

        return updated.filter { it.status == RequestStatus.ACTIVE }
    }

    fun getRequestsByUser(userId: String): List<BloodRequest> {
        val requests = jsonFileManager.readList<BloodRequest>(JsonFileManager.BLOOD_REQUESTS_FILE)
        return requests.filter { it.requestedBy == userId }
    }

    fun getRequestById(requestId: String): BloodRequest? {
        val requests = jsonFileManager.readList<BloodRequest>(JsonFileManager.BLOOD_REQUESTS_FILE)
        return requests.find { it.requestId == requestId }
    }

    fun updateRequestStatus(requestId: String, status: RequestStatus) {
        jsonFileManager.updateItem<BloodRequest>(JsonFileManager.BLOOD_REQUESTS_FILE,
            predicate = { it.requestId == requestId },
            transform = { it.copy(status = status) }
        )
    }

    fun hasAlreadyResponded(requestId: String, donorId: String): Boolean {
        val responses = jsonFileManager.readList<DonorResponse>(JsonFileManager.RESPONSES_FILE)
        return responses.any { it.requestId == requestId && it.donorId == donorId }
    }

    fun acceptRequest(requestId: String, donorId: String, donorName: String, donorBloodGroup: String, donorPhone: String): Result<DonorResponse> {
        // Prevent duplicate responses
        if (hasAlreadyResponded(requestId, donorId)) {
            return Result.failure(Exception("You have already responded to this request"))
        }

        val response = DonorResponse(
            responseId = UUID.randomUUID().toString(),
            requestId = requestId,
            donorId = donorId,
            donorName = donorName,
            donorBloodGroup = donorBloodGroup,
            donorPhone = donorPhone,
            status = ResponseStatus.ACCEPTED,
            respondedAt = System.currentTimeMillis()
        )
        jsonFileManager.addItem(JsonFileManager.RESPONSES_FILE, response)
        return Result.success(response)
    }

    fun declineRequest(requestId: String, donorId: String, donorName: String, donorBloodGroup: String, donorPhone: String): Result<DonorResponse> {
        // Prevent duplicate responses
        if (hasAlreadyResponded(requestId, donorId)) {
            return Result.failure(Exception("You have already responded to this request"))
        }

        val response = DonorResponse(
            responseId = UUID.randomUUID().toString(),
            requestId = requestId,
            donorId = donorId,
            donorName = donorName,
            donorBloodGroup = donorBloodGroup,
            donorPhone = "",  // Privacy: don't store phone for declined responses
            status = ResponseStatus.DECLINED,
            respondedAt = System.currentTimeMillis()
        )
        jsonFileManager.addItem(JsonFileManager.RESPONSES_FILE, response)
        return Result.success(response)
    }

    fun getResponsesForRequest(requestId: String): List<DonorResponse> {
        val responses = jsonFileManager.readList<DonorResponse>(JsonFileManager.RESPONSES_FILE)
        return responses.filter { it.requestId == requestId }
    }

    fun getResponsesByDonor(donorId: String): List<DonorResponse> {
        val responses = jsonFileManager.readList<DonorResponse>(JsonFileManager.RESPONSES_FILE)
        return responses.filter { it.donorId == donorId }
    }
}
