package com.crypto.container.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.crypto.container.R
import com.crypto.container.db.AppDatabase
import com.crypto.container.db.Note
import com.crypto.container.security.SecureFlags
import kotlinx.coroutines.launch

class NoteViewActivity : AppCompatActivity() {

    private var noteId: Long = -1
    private var db: AppDatabase? = null

    private fun getDb(): AppDatabase {
        if (db == null) {
            db = AppDatabase.get(this, AppDatabase.currentPassphrase() ?: ByteArray(0), AppDatabase.getCurrentProfile())
        }
        return db!!
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_note_view)

        noteId = intent.getLongExtra("noteId", -1)

        val etTitle = findViewById<EditText>(R.id.etNoteTitle)
        val etText = findViewById<EditText>(R.id.etNoteText)
        val btnSave = findViewById<Button>(R.id.btnSaveNote)
        val btnBack = findViewById<Button>(R.id.btnBack)

        if (noteId > 0) {
            // Редактирование существующей заметки
            lifecycleScope.launch {
                try {
                    val note = getDb().noteDao().getById(noteId)
                    if (note != null) {
                        etTitle.setText(note.title)
                        etText.setText(note.text)
                    } else {
                        Toast.makeText(this@NoteViewActivity, "Заметка не найдена", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@NoteViewActivity, "Ошибка загрузки заметки", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text?.toString()?.trim().orEmpty()
            val text = etText.text?.toString()?.trim().orEmpty()

            if (title.isEmpty()) {
                Toast.makeText(this, "Введите название заметки", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    if (noteId > 0) {
                        // Обновление существующей заметки
                        val note = getDb().noteDao().getById(noteId)
                        if (note != null) {
                            getDb().noteDao().update(
                                note.copy(
                                    title = title,
                                    text = text
                                )
                            )
                            Toast.makeText(this@NoteViewActivity, "Заметка сохранена", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    } else {
                        // Создание новой заметки
                        getDb().noteDao().insert(
                            Note(
                                title = title,
                                text = text,
                                ts = System.currentTimeMillis()
                            )
                        )
                        Toast.makeText(this@NoteViewActivity, "Заметка создана", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@NoteViewActivity, "Ошибка сохранения заметки", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}

