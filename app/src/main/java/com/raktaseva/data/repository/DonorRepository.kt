package com.raktaseva.data.repository

import com.raktaseva.data.local.JsonFileManager
import com.raktaseva.data.model.Donor
import com.raktaseva.utils.HaversineUtils
import java.util.UUID

class DonorRepository(private val jsonFileManager: JsonFileManager) {

    fun registerDonor(donor: Donor): Result<Donor> {
        val donors = jsonFileManager.readList<Donor>(JsonFileManager.DONORS_FILE)

        if (donors.any { it.userId == donor.userId }) {
            return Result.failure(Exception("Donor profile already exists"))
        }

        val newDonor = donor.copy(id = UUID.randomUUID().toString())
        jsonFileManager.addItem(JsonFileManager.DONORS_FILE, newDonor)
        return Result.success(newDonor)
    }

    fun getDonorByUserId(userId: String): Donor? {
        val donors = jsonFileManager.readList<Donor>(JsonFileManager.DONORS_FILE)
        return donors.find { it.userId == userId }
    }

    fun getDonorById(donorId: String): Donor? {
        val donors = jsonFileManager.readList<Donor>(JsonFileManager.DONORS_FILE)
        return donors.find { it.id == donorId }
    }

    fun getAllDonors(): List<Donor> {
        return jsonFileManager.readList(JsonFileManager.DONORS_FILE)
    }

    fun getAvailableDonors(bloodGroup: String): List<Donor> {
        val donors = jsonFileManager.readList<Donor>(JsonFileManager.DONORS_FILE)
        val ninetyDaysMs = 90L * 24 * 60 * 60 * 1000
        val cutoff = System.currentTimeMillis() - ninetyDaysMs

        return donors.filter { donor ->
            donor.bloodGroup == bloodGroup &&
            donor.isAvailable &&
            (donor.lastDonationDate == 0L || donor.lastDonationDate < cutoff)
        }
    }

    fun getNearbyDonors(
        bloodGroup: String,
        hospitalLat: Double,
        hospitalLng: Double,
        radiusKm: Double = 10.0
    ): List<Donor> {
        return getAvailableDonors(bloodGroup).filter { donor ->
            val distance = HaversineUtils.distance(
                donor.latitude, donor.longitude,
                hospitalLat, hospitalLng
            )
            distance <= radiusKm
        }
    }

    fun updateDonor(donor: Donor) {
        jsonFileManager.updateItem<Donor>(JsonFileManager.DONORS_FILE,
            predicate = { it.id == donor.id },
            transform = { donor }
        )
    }

    fun markDonated(donorId: String) {
        jsonFileManager.updateItem<Donor>(JsonFileManager.DONORS_FILE,
            predicate = { it.id == donorId },
            transform = { it.copy(lastDonationDate = System.currentTimeMillis(), isAvailable = false) }
        )
    }

    fun refreshAvailability() {
        val ninetyDaysMs = 90L * 24 * 60 * 60 * 1000
        val cutoff = System.currentTimeMillis() - ninetyDaysMs
        val donors = jsonFileManager.readList<Donor>(JsonFileManager.DONORS_FILE)
        val updated = donors.map { donor ->
            if (!donor.isAvailable && donor.lastDonationDate < cutoff) {
                donor.copy(isAvailable = true)
            } else donor
        }
        jsonFileManager.writeList(JsonFileManager.DONORS_FILE, updated)
    }
}
