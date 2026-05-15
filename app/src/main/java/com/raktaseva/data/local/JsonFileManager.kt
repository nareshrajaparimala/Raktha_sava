package com.raktaseva.data.local

import android.content.Context
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlinx.serialization.builtins.ListSerializer
import java.io.File

class JsonFileManager(private val context: Context) {

    @PublishedApi
    internal val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun getFile(fileName: String): File {
        val dir = File(context.filesDir, "raktaseva_data")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, fileName)
    }

    fun readRawString(fileName: String): String {
        val file = getFile(fileName)
        return if (file.exists()) file.readText() else "[]"
    }

    fun writeRawString(fileName: String, content: String) {
        val file = getFile(fileName)
        file.writeText(content)
    }

    inline fun <reified T> readList(fileName: String): List<T> {
        val content = readRawString(fileName)
        return try {
            json.decodeFromString(ListSerializer(serializer<T>()), content)
        } catch (e: Exception) {
            emptyList()
        }
    }

    inline fun <reified T> writeList(fileName: String, data: List<T>) {
        val content = json.encodeToString(ListSerializer(serializer<T>()), data)
        writeRawString(fileName, content)
    }

    inline fun <reified T> addItem(fileName: String, item: T) {
        val list = readList<T>(fileName).toMutableList()
        list.add(item)
        writeList(fileName, list)
    }

    inline fun <reified T> updateItem(
        fileName: String,
        predicate: (T) -> Boolean,
        transform: (T) -> T
    ) {
        val list = readList<T>(fileName).map { item ->
            if (predicate(item)) transform(item) else item
        }
        writeList(fileName, list)
    }

    inline fun <reified T> removeItem(fileName: String, predicate: (T) -> Boolean) {
        val list = readList<T>(fileName).filterNot(predicate)
        writeList(fileName, list)
    }

    companion object {
        const val USERS_FILE = "users.json"
        const val DONORS_FILE = "donors.json"
        const val BLOOD_REQUESTS_FILE = "blood_requests.json"
        const val RESPONSES_FILE = "responses.json"
        const val SESSION_FILE = "session.json"
    }
}
