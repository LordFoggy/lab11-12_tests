package com.example.noteapp

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Говорим студии использовать Robolectric для симуляции Android-среды

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class NoteRepositoryTest {

    private lateinit var repository: NoteRepository

    // @Before означает, что этот кусок кода выполняется ПЕРЕД каждым тестом,
    // чтобы мы всегда начинали с чистого листа
    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        repository = NoteRepository(context)
        repository.saveNotes(emptyList()) // Очищаем базу
    }

    @Test
    fun testCreateAndLoadNote() {
        // 1. Создаем тестовую заметку
        val expectedNote = Note(id = 1, title = "Тестовая заметка", content = "Описание")

        // 2. Сохраняем
        repository.saveNotes(listOf(expectedNote))

        // 3. Загружаем (читаем)
        val loadedNotes = repository.getNotes()

        // 4. Проверяем: список не пустой? Там ровно 1 заметка? Названия совпадают?
        assertEquals(1, loadedNotes.size)
        assertEquals("Тестовая заметка", loadedNotes[0].title)
    }

    @Test
    fun testUpdateNote() {
        // Сохраняем исходную заметку
        val originalNote = Note(id = 1, title = "Старое название", content = "Текст")
        repository.saveNotes(listOf(originalNote))

        // Имитируем редактирование (загрузили, поменяли, сохранили)
        val notesToEdit = repository.getNotes()
        notesToEdit[0].title = "Новое название"
        repository.saveNotes(notesToEdit)

        // Загружаем заново и проверяем, что изменения сохранились
        val updatedNotes = repository.getNotes()
        assertEquals("Новое название", updatedNotes[0].title)
    }

    @Test
    fun testDeleteNote() {
        // Создаем две заметки
        val note1 = Note(id = 1, title = "Первая", content = "")
        val note2 = Note(id = 2, title = "Вторая", content = "")
        repository.saveNotes(listOf(note1, note2))

        // Имитируем удаление первой заметки (как мы это делали в адаптере)
        var currentNotes = repository.getNotes()
        currentNotes = currentNotes.filter { it.id != 1 }.toMutableList()
        repository.saveNotes(currentNotes)

        // Проверяем: осталась только одна заметка? Это "Вторая"?
        val finalNotes = repository.getNotes()
        assertEquals(1, finalNotes.size)
        assertEquals(2, finalNotes[0].id)
        assertEquals("Вторая", finalNotes[0].title)
    }
}