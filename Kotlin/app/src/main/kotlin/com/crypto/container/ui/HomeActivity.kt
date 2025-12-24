package com.crypto.container.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.db.AppDatabase
import com.crypto.container.db.Note
import com.crypto.container.security.PinVault
import com.crypto.container.security.SecureFlags
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {

    private var db: AppDatabase? = null

    private fun getDb(): AppDatabase {
        if (db == null) {
            db = AppDatabase.get(this, AppDatabase.currentPassphrase() ?: ByteArray(0), AppDatabase.getCurrentProfile())
        }
        return db!!
    }

    private lateinit var adapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SecureFlags.apply(this)
        supportActionBar?.hide()
        setContentView(R.layout.activity_home)

        setupButtons()
        setupNotes()
    }

    private fun setupButtons() {
        findViewById<android.widget.FrameLayout>(R.id.btnBrowser).setOnClickListener {
            startActivity(Intent(this, BrowserActivity::class.java))
        }

        findViewById<android.widget.FrameLayout>(R.id.btnFiles).setOnClickListener {
            startActivity(Intent(this, FileManagerActivity::class.java))
        }

        findViewById<android.widget.FrameLayout>(R.id.btnPasswords).setOnClickListener {
            startActivity(Intent(this, PasswordsActivity::class.java))
        }

        findViewById<android.widget.FrameLayout>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        findViewById<android.widget.FrameLayout>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun setupNotes() {
        val etNoteTitle = findViewById<EditText>(R.id.etNoteTitle)
        val etNote = findViewById<EditText>(R.id.etNote)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val btnAdd = findViewById<Button>(R.id.btnAddNote)
        val rv = findViewById<RecyclerView>(R.id.rvNotes)

        adapter = NotesAdapter(
            onDelete = { noteId ->
                lifecycleScope.launch {
                    try {
                        getDb().noteDao().delete(noteId)
                        refreshNotes(etSearch.text?.toString()?.trim().orEmpty())
                    } catch (e: Exception) {
                        if (AppDatabase.isDatabaseError(e)) {
                            AppDatabase.deleteDatabase(this@HomeActivity)
                            db = null // Сбрасываем кэш
                            val passphrase = AppDatabase.currentPassphrase() ?: ByteArray(0)
                            getDb() // Пересоздаем базу
                            refreshNotes(etSearch.text?.toString()?.trim().orEmpty())
                        } else {
                            e.printStackTrace()
                        }
                    }
                }
            },
            onClick = { noteId ->
                val intent = Intent(this, NoteViewActivity::class.java)
                intent.putExtra("noteId", noteId)
                startActivity(intent)
            }
        )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnAdd.setOnClickListener {
            val title = etNoteTitle.text?.toString()?.trim().orEmpty()
            val text = etNote.text?.toString()?.trim().orEmpty()

            if (title.isEmpty()) {
                android.widget.Toast.makeText(this, "Введите название заметки", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    getDb().noteDao().insert(
                        Note(
                            title = title,
                            text = text,
                            ts = System.currentTimeMillis()
                        )
                    )
                    etNoteTitle.setText("")
                    etNote.setText("")
                    refreshNotes(etSearch.text?.toString()?.trim().orEmpty())
                } catch (e: Exception) {
                    if (AppDatabase.isDatabaseError(e)) {
                        AppDatabase.deleteDatabase(this@HomeActivity)
                        db = null // Сбрасываем кэш
                        val passphrase = AppDatabase.currentPassphrase() ?: ByteArray(0)
                        getDb() // Пересоздаем базу
                        // Повторяем вставку
                        try {
                            getDb().noteDao().insert(
                                Note(
                                    title = title,
                                    text = text,
                                    ts = System.currentTimeMillis()
                                )
                            )
                            etNoteTitle.setText("")
                            etNote.setText("")
                            refreshNotes(etSearch.text?.toString()?.trim().orEmpty())
                        } catch (e2: Exception) {
                            e2.printStackTrace()
                        }
                    } else {
                        e.printStackTrace()
                    }
                }
            }
        }

        etSearch.setOnEditorActionListener { _, _, _ ->
            refreshNotes(etSearch.text?.toString()?.trim().orEmpty())
            true
        }

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                refreshNotes(s?.toString()?.trim().orEmpty())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        refreshNotes("")
    }

    private fun refreshNotes(searchQuery: String) {
        lifecycleScope.launch {
            try {
                val allNotes = getDb().noteDao().all()
                val filtered = if (searchQuery.isBlank()) {
                    allNotes
                } else {
                    allNotes.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                                it.text.contains(searchQuery, ignoreCase = true)
                    }
                }
                adapter.submit(filtered)
            } catch (e: Exception) {
                // Если ошибка "file is not a database", удаляем старую базу и пересоздаем
                if (AppDatabase.isDatabaseError(e)) {
                    AppDatabase.deleteDatabase(this@HomeActivity)
                    db = null // Сбрасываем кэш
                    // Пересоздаем базу данных
                    val passphrase = AppDatabase.currentPassphrase() ?: ByteArray(0)
                    getDb() // Пересоздаем базу
                    // Повторяем запрос
                    try {
                        val allNotes = getDb().noteDao().all()
                        val filtered = if (searchQuery.isBlank()) {
                            allNotes
                        } else {
                            allNotes.filter {
                                it.title.contains(searchQuery, ignoreCase = true) ||
                                        it.text.contains(searchQuery, ignoreCase = true)
                            }
                        }
                        adapter.submit(filtered)
                    } catch (e2: Exception) {
                        e2.printStackTrace()
                        adapter.submit(emptyList())
                    }
                } else {
                    e.printStackTrace()
                    adapter.submit(emptyList())
                }
            }
        }
    }


    override fun onResume() {
        super.onResume()
        val etSearch = findViewById<EditText>(R.id.etSearch)
        refreshNotes(etSearch?.text?.toString()?.trim().orEmpty())
    }
}