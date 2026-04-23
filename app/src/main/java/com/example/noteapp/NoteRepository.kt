package com.example.noteapp // Ваша строка package

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class NoteRepository(context: Context) {
    // SharedPreferences - это встроенное хранилище Android типа "ключ-значение"
    private val prefs = context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Сохранение всего списка заметок
    fun saveNotes(notes: List<Note>) {
        val jsonString = gson.toJson(notes) // Превращаем список объектов в текст (JSON)
        prefs.edit().putString("notes_list", jsonString).apply() // Сохраняем текст в память
    }

    // Загрузка списка заметок
    fun getNotes(): MutableList<Note> {
        val jsonString = prefs.getString("notes_list", null)
        if (jsonString == null) {
            return mutableListOf() // Если ничего нет, возвращаем пустой список
        }
        // Магия Gson: превращаем текст обратно в список объектов Note
        val type = object : TypeToken<MutableList<Note>>() {}.type
        return gson.fromJson(jsonString, type)
    }
}