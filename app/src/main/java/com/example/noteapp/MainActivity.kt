package com.example.noteapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: NoteAdapter
    private lateinit var repository: NoteRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = NoteRepository(this)

        // Настраиваем наш RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewNotes)
        // Говорим списку располагать элементы вертикально
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Подключаем адаптер и прописываем логику кликов
        adapter = NoteAdapter(emptyList(),
            onNoteClick = { clickedNote ->
                // Переходим на экран редактирования и передаем ID заметки
                val intent = Intent(this, NoteActivity::class.java)
                intent.putExtra("NOTE_ID", clickedNote.id)
                startActivity(intent)
            },
            onNoteLongClick = { noteToDelete ->
                // Удаляем заметку
                val currentNotes = repository.getNotes()
                // Фильтруем список: оставляем все, кроме той, которую удаляем
                val updatedNotes = currentNotes.filter { it.id != noteToDelete.id }

                repository.saveNotes(updatedNotes) // Сохраняем обновленный список
                adapter.updateNotes(updatedNotes.reversed()) // Обновляем экран

                android.widget.Toast.makeText(this, "Заметка удалена", android.widget.Toast.LENGTH_SHORT).show()
            }
        )
        recyclerView.adapter = adapter

        // Кнопка добавления (уже знакомая нам логика)
        val fabAddNote = findViewById<FloatingActionButton>(R.id.fabAddNote)
        fabAddNote.setOnClickListener {
            val intent = Intent(this, NoteActivity::class.java)
            startActivity(intent)
        }
    }

    // Этот метод срабатывает каждый раз, когда экран появляется перед пользователем
    override fun onResume() {
        super.onResume()

        // 1. Достаем заметки из нашей памяти
        val notes = repository.getNotes()

        // 2. Переворачиваем список, чтобы новые заметки были сверху
        val reversedNotes = notes.reversed()

        // 3. Отдаем адаптеру свежие данные для перерисовки экрана
        adapter.updateNotes(reversedNotes)
    }
}