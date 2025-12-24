package com.crypto.container.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.db.AppDatabase
import com.crypto.container.db.Password
import com.crypto.container.security.SecureFlags
import kotlinx.coroutines.launch

class PasswordsActivity : AppCompatActivity() {

    private var db: AppDatabase? = null
    
    private fun getDb(): AppDatabase {
        if (db == null) {
            db = AppDatabase.get(this, AppDatabase.currentPassphrase() ?: ByteArray(0), AppDatabase.getCurrentProfile())
        }
        return db!!
    }

    private lateinit var adapter: PasswordsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_passwords)

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnAdd = findViewById<Button>(R.id.btnAddPassword)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val rv = findViewById<RecyclerView>(R.id.rvPasswords)

        btnBack.setOnClickListener {
            finish()
        }

        btnAdd.setOnClickListener {
            val intent = Intent(this, PasswordViewActivity::class.java)
            intent.putExtra("passwordId", -1L)
            startActivity(intent)
        }

        adapter = PasswordsAdapter(
            onDelete = { passwordId ->
                lifecycleScope.launch {
                    try {
                        getDb().passwordDao().delete(passwordId)
                        refreshPasswords(etSearch.text?.toString()?.trim().orEmpty())
                        Toast.makeText(this@PasswordsActivity, "Пароль удален", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this@PasswordsActivity, "Ошибка удаления", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onClick = { passwordId ->
                val intent = Intent(this, PasswordViewActivity::class.java)
                intent.putExtra("passwordId", passwordId)
                startActivity(intent)
            },
            onCopyPassword = { password ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Пароль", password)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Пароль скопирован", Toast.LENGTH_SHORT).show()
            },
            onCopyUsername = { username ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Логин", username)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Логин скопирован", Toast.LENGTH_SHORT).show()
            }
        )

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                refreshPasswords(s?.toString()?.trim().orEmpty())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        refreshPasswords("")
    }

    override fun onResume() {
        super.onResume()
        val etSearch = findViewById<EditText>(R.id.etSearch)
        refreshPasswords(etSearch?.text?.toString()?.trim().orEmpty())
    }

    private fun refreshPasswords(searchQuery: String) {
        lifecycleScope.launch {
            try {
                val allPasswords = if (searchQuery.isBlank()) {
                    getDb().passwordDao().all()
                } else {
                    getDb().passwordDao().search("%$searchQuery%")
                }
                adapter.submit(allPasswords)
            } catch (e: Exception) {
                e.printStackTrace()
                adapter.submit(emptyList())
            }
        }
    }
}

