package com.example.noteapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class NoteActivity : AppCompatActivity() {

    private var editingNoteId: Int = -1 // Переменная для хранения ID (если мы редактируем)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_note)

        val editTitle = findViewById<EditText>(R.id.editTitle)
        val editContent = findViewById<EditText>(R.id.editContent)
        val buttonSave = findViewById<Button>(R.id.buttonSave)

        val repository = NoteRepository(this)

        // Проверяем, передали ли нам ID заметки с прошлого экрана
        editingNoteId = intent.getIntExtra("NOTE_ID", -1)

        // Если ID не -1, значит мы зашли РЕДАКТИРОВАТЬ
        if (editingNoteId != -1) {
            val notes = repository.getNotes()
            val noteToEdit = notes.find { it.id == editingNoteId }
            if (noteToEdit != null) {
                // Подставляем старый текст в поля
                editTitle.setText(noteToEdit.title)
                editContent.setText(noteToEdit.content)
            }
        }

        buttonSave.setOnClickListener {
            val title = editTitle.text.toString()
            val content = editContent.text.toString()

            if (title.isBlank() && content.isBlank()) {
                Toast.makeText(this, "Заметка пустая!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val notes = repository.getNotes()

            if (editingNoteId != -1) {
                // ОБНОВЛЯЕМ СУЩЕСТВУЮЩУЮ
                val index = notes.indexOfFirst { it.id == editingNoteId }
                if (index != -1) {
                    notes[index].title = title
                    notes[index].content = content
                }
            } else {
                // СОЗДАЕМ НОВУЮ
                val newId = if (notes.isEmpty()) 1 else notes.maxOf { it.id } + 1
                notes.add(Note(id = newId, title = title, content = content))
            }

            repository.saveNotes(notes)
            finish()
        }
    }
}