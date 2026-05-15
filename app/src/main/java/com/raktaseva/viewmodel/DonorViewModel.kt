package com.raktaseva.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.raktaseva.data.local.JsonFileManager
import com.raktaseva.data.model.Donor
import com.raktaseva.data.repository.DonorRepository
import com.raktaseva.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class DonorState(
    val currentDonor: Donor? = null,
    val nearbyDonors: List<Donor> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val registrationSuccess: Boolean = false
)

class DonorViewModel(application: Application) : AndroidViewModel(application) {

    private val jsonFileManager = JsonFileManager(application)
    private val donorRepository = DonorRepository(jsonFileManager)

    private val _donorState = MutableStateFlow(DonorState())
    val donorState: StateFlow<DonorState> = _donorState

    fun loadDonorProfile(userId: String) {
        viewModelScope.launch {
            val donor = donorRepository.getDonorByUserId(userId)
            _donorState.value = _donorState.value.copy(currentDonor = donor)
        }
    }

    fun registerDonor(donor: Donor) {
        viewModelScope.launch {
            _donorState.value = _donorState.value.copy(isLoading = true, error = null)
            val result = donorRepository.registerDonor(donor)
            result.fold(
                onSuccess = { newDonor ->
                    _donorState.value = _donorState.value.copy(
                        currentDonor = newDonor,
                        isLoading = false,
                        registrationSuccess = true
                    )
                },
                onFailure = { e ->
                    _donorState.value = _donorState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            )
        }
    }

    fun getNearbyDonors(bloodGroup: String, lat: Double, lng: Double) {
        viewModelScope.launch {
            donorRepository.refreshAvailability()
            val donors = donorRepository.getNearbyDonors(bloodGroup, lat, lng)
            _donorState.value = _donorState.value.copy(nearbyDonors = donors)
        }
    }

    fun updateDonorLocation(donorId: String, lat: Double, lng: Double) {
        viewModelScope.launch {
            val donor = donorRepository.getDonorById(donorId) ?: return@launch
            donorRepository.updateDonor(donor.copy(latitude = lat, longitude = lng))
            _donorState.value = _donorState.value.copy(currentDonor = donor.copy(latitude = lat, longitude = lng))
        }
    }

    fun markDonated(donorId: String) {
        viewModelScope.launch {
            donorRepository.markDonated(donorId)
            val donor = donorRepository.getDonorById(donorId)
            _donorState.value = _donorState.value.copy(currentDonor = donor)
        }
    }

    fun toggleAvailability(donorId: String) {
        viewModelScope.launch {
            val donor = donorRepository.getDonorById(donorId) ?: return@launch
            if (!donor.isAvailable && !DateUtils.isEligibleToDonate(donor.lastDonationDate)) {
                _donorState.value = _donorState.value.copy(
                    error = "Cannot toggle. ${DateUtils.daysUntilEligible(donor.lastDonationDate)} days until eligible."
                )
                return@launch
            }
            val updated = donor.copy(isAvailable = !donor.isAvailable)
            donorRepository.updateDonor(updated)
            _donorState.value = _donorState.value.copy(currentDonor = updated)
        }
    }

    fun clearError() {
        _donorState.value = _donorState.value.copy(error = null)
    }

    fun clearRegistrationSuccess() {
        _donorState.value = _donorState.value.copy(registrationSuccess = false)
    }
}
