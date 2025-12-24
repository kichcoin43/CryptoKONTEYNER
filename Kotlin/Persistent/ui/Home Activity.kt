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

    private val db by lazy { 
        AppDatabase.get(this, AppDatabase.currentPassphrase() ?: ByteArray(0), AppDatabase.getCurrentProfile()) 
    }

    private lateinit var adapter: NotesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_home)

        setupButtons()
        setupNotes()
    }

    private fun setupButtons() {
        findViewById<Button>(R.id.btnBrowser).setOnClickListener {
            startActivity(Intent(this, BrowserActivity::class.java))
        }

        findViewById<Button>(R.id.btnFiles).setOnClickListener {
            startActivity(Intent(this, FileManagerActivity::class.java))
        }

        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun setupNotes() {
        val etNote = findViewById<EditText>(R.id.etNote)
        val btnAdd = findViewById<Button>(R.id.btnAddNote)
        val rv = findViewById<RecyclerView>(R.id.rvNotes)

        adapter = NotesAdapter { noteId ->
            lifecycleScope.launch {
                db.noteDao().delete(noteId)
                refreshNotes()
            }
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnAdd.setOnClickListener {
            val text = etNote.text?.toString()?.trim().orEmpty()
            
            if (text.isNotEmpty()) {
                lifecycleScope.launch {
                    db.noteDao().insert(
                        Note(
                            text = text,
                            ts = System.currentTimeMillis()
                        )
                    )
                    etNote.setText("")
                    refreshNotes()
                }
            }
        }

        refreshNotes()
    }

    private fun refreshNotes() {
        lifecycleScope.launch {
            val notes = db.noteDao().all()
            adapter.submit(notes)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshNotes()
    }

    override fun onPause() {
        super.onPause()
        
        if (PinVault(this).autoLock()) {
            AppDatabase.clear()
            finish()
        }
    }
}