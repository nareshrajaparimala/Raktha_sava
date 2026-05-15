package com.raktaseva.data.repository

import com.raktaseva.data.local.JsonFileManager
import com.raktaseva.data.model.User
import com.raktaseva.data.model.UserRole
import com.raktaseva.utils.HashUtils
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.UUID

@Serializable
data class SessionData(val userId: String)

class UserRepository(private val jsonFileManager: JsonFileManager) {

    private val json = Json { ignoreUnknownKeys = true }

    fun register(name: String, email: String, password: String, role: UserRole = UserRole.DONOR): Result<User> {
        val existingUsers = jsonFileManager.readList<User>(JsonFileManager.USERS_FILE)

        // Case-insensitive email check - store email in lowercase
        val normalizedEmail = email.trim().lowercase()
        if (existingUsers.any { it.email.equals(normalizedEmail, ignoreCase = true) }) {
            return Result.failure(Exception("Email already registered"))
        }

        val user = User(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            email = normalizedEmail,
            passwordHash = HashUtils.sha256(password),
            role = role,
            createdAt = System.currentTimeMillis()
        )

        jsonFileManager.addItem(JsonFileManager.USERS_FILE, user)
        saveSession(user.id)
        return Result.success(user)
    }

    fun login(email: String, password: String): Result<User> {
        val users = jsonFileManager.readList<User>(JsonFileManager.USERS_FILE)
        val normalizedEmail = email.trim().lowercase()
        val user = users.find {
            it.email.equals(normalizedEmail, ignoreCase = true) &&
            it.passwordHash == HashUtils.sha256(password)
        }

        return if (user != null) {
            saveSession(user.id)
            Result.success(user)
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }

    fun getCurrentUser(): User? {
        val sessionData = jsonFileManager.readRawString(JsonFileManager.SESSION_FILE)
        if (sessionData.isBlank() || sessionData == "[]") return null

        val userId = try {
            json.decodeFromString<SessionData>(sessionData).userId
        } catch (e: Exception) {
            // Handle legacy format with quoted string
            sessionData.trim().removeSurrounding("\"")
        }

        if (userId.isBlank()) return null

        val users = jsonFileManager.readList<User>(JsonFileManager.USERS_FILE)
        return users.find { it.id == userId }
    }

    fun logout() {
        jsonFileManager.writeRawString(JsonFileManager.SESSION_FILE, "")
    }

    private fun saveSession(userId: String) {
        val session = json.encodeToString(SessionData.serializer(), SessionData(userId))
        jsonFileManager.writeRawString(JsonFileManager.SESSION_FILE, session)
    }

    fun getUserById(userId: String): User? {
        val users = jsonFileManager.readList<User>(JsonFileManager.USERS_FILE)
        return users.find { it.id == userId }
    }
}
