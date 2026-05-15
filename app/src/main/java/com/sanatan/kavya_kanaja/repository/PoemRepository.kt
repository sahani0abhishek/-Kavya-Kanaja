package com.sanatan.kavya_kanaja.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sanatan.kavya_kanaja.model.Poem
import java.io.InputStreamReader

class PoemRepository(private val context: Context) {
    fun getPoems(): List<Poem> {
        return try {
            val inputStream = context.assets.open("poems.json")
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<List<Poem>>() {}.type
            Gson().fromJson(reader, type)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
