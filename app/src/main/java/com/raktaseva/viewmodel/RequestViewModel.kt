package com.raktaseva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.data.local.JsonFileManager
import com.raktaseva.data.model.*
import com.raktaseva.data.repository.BloodRequestRepository
import com.raktaseva.data.repository.DonorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RequestState(
    val activeRequests: List<BloodRequest> = emptyList(),
    val myRequests: List<BloodRequest> = emptyList(),
    val selectedRequest: BloodRequest? = null,
    val responses: List<DonorResponse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val postSuccess: Boolean = false
)

class RequestViewModel(application: Application) : AndroidViewModel(application) {

    private val jsonFileManager = JsonFileManager(application)
    private val requestRepository = BloodRequestRepository(jsonFileManager)
    private val donorRepository = DonorRepository(jsonFileManager)

    private val _requestState = MutableStateFlow(RequestState())
    val requestState: StateFlow<RequestState> = _requestState

    fun loadActiveRequests() {
        viewModelScope.launch {
            _requestState.value = _requestState.value.copy(isLoading = true)
            val requests = requestRepository.getAllActiveRequests()
            _requestState.value = _requestState.value.copy(
                activeRequests = requests.sortedByDescending { it.createdAt },
                isLoading = false
            )
        }
    }

    fun loadMyRequests(userId: String) {
        viewModelScope.launch {
            val requests = requestRepository.getRequestsByUser(userId)
            _requestState.value = _requestState.value.copy(
                myRequests = requests.sortedByDescending { it.createdAt }
            )
        }
    }

    fun loadRequestDetail(requestId: String) {
        viewModelScope.launch {
            val request = requestRepository.getRequestById(requestId)
            val responses = requestRepository.getResponsesForRequest(requestId)
            _requestState.value = _requestState.value.copy(
                selectedRequest = request,
                responses = responses
            )
        }
    }

    fun postBloodRequest(request: BloodRequest) {
        viewModelScope.launch {
            _requestState.value = _requestState.value.copy(isLoading = true, error = null)
            val result = requestRepository.postRequest(request)
            result.fold(
                onSuccess = {
                    _requestState.value = _requestState.value.copy(
                        isLoading = false,
                        postSuccess = true
                    )
                    loadActiveRequests()
                },
                onFailure = { e ->
                    _requestState.value = _requestState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            )
        }
    }

    fun acceptRequest(requestId: String, donor: Donor) {
        viewModelScope.launch {
            val result = requestRepository.acceptRequest(
                requestId = requestId,
                donorId = donor.id,
                donorName = donor.name,
                donorBloodGroup = donor.bloodGroup,
                donorPhone = donor.phone
            )
            result.fold(
                onSuccess = { loadRequestDetail(requestId) },
                onFailure = { e ->
                    _requestState.value = _requestState.value.copy(error = e.message)
                    loadRequestDetail(requestId)
                }
            )
        }
    }

    fun declineRequest(requestId: String, donor: Donor) {
        viewModelScope.launch {
            val result = requestRepository.declineRequest(
                requestId = requestId,
                donorId = donor.id,
                donorName = donor.name,
                donorBloodGroup = donor.bloodGroup,
                donorPhone = donor.phone
            )
            result.fold(
                onSuccess = { loadRequestDetail(requestId) },
                onFailure = { e ->
                    _requestState.value = _requestState.value.copy(error = e.message)
                    loadRequestDetail(requestId)
                }
            )
        }
    }

    fun cancelRequest(requestId: String) {
        viewModelScope.launch {
            requestRepository.updateRequestStatus(requestId, RequestStatus.CANCELLED)
            loadActiveRequests()
            // Also reload the selected request detail to reflect updated status
            val updatedRequest = requestRepository.getRequestById(requestId)
            _requestState.value = _requestState.value.copy(selectedRequest = updatedRequest)
        }
    }

    fun clearPostSuccess() {
        _requestState.value = _requestState.value.copy(postSuccess = false)
    }

    fun clearError() {
        _requestState.value = _requestState.value.copy(error = null)
    }
}
