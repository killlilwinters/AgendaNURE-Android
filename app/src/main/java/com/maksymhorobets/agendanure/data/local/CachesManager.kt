package com.maksymhorobets.agendanure.data.local

import android.content.Context
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import java.io.File
import kotlin.reflect.KType
import kotlin.reflect.typeOf

interface CachesManager {
    suspend fun <T> save(objectToSave: T, key: String, serializer: KSerializer<T>)
    suspend fun <T> load(key: String, deserializer: KSerializer<T>): T?
}

class FileCachesManager(private val context: Context, private val json: Json) : CachesManager {
    
    // Equivalent of applicationSupportDirectory
    private val cachesDir: File
        get() = File(context.filesDir, "Caches").apply { if (!exists()) mkdirs() }
        
    override suspend fun <T> save(objectToSave: T, key: String, serializer: KSerializer<T>) {
        try {
            val file = File(cachesDir, "$key.json")
            val data = json.encodeToString(serializer, objectToSave)
            file.writeText(data)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun <T> load(key: String, deserializer: KSerializer<T>): T? {
        return try {
            val file = File(cachesDir, "$key.json")
            if (!file.exists()) return null
            val data = file.readText()
            json.decodeFromString(deserializer, data)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
