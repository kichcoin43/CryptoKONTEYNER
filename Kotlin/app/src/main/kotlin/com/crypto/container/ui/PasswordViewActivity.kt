package com.crypto.container.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.crypto.container.R
import com.crypto.container.db.AppDatabase
import com.crypto.container.db.Password
import com.crypto.container.security.SecureFlags
import com.crypto.container.util.PasswordGenerator
import kotlinx.coroutines.launch

class PasswordViewActivity : AppCompatActivity() {

    private var passwordId: Long = -1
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
        setContentView(R.layout.activity_password_view)

        passwordId = intent.getLongExtra("passwordId", -1)

        val etTitle = findViewById<EditText>(R.id.etPasswordTitle)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etUrl = findViewById<EditText>(R.id.etUrl)
        val etNotes = findViewById<EditText>(R.id.etNotes)
        val btnGenerate = findViewById<Button>(R.id.btnGeneratePassword)
        val btnCopyPassword = findViewById<Button>(R.id.btnCopyPassword)
        val btnCopyUsername = findViewById<Button>(R.id.btnCopyUsername)
        val btnSave = findViewById<Button>(R.id.btnSavePassword)
        val btnBack = findViewById<Button>(R.id.btnBack)

        if (passwordId > 0) {
            lifecycleScope.launch {
                try {
                    val password = getDb().passwordDao().getById(passwordId)
                    if (password != null) {
                        etTitle.setText(password.title)
                        etUsername.setText(password.username)
                        etPassword.setText(password.password)
                        etUrl.setText(password.url)
                        etNotes.setText(password.notes)
                    } else {
                        Toast.makeText(this@PasswordViewActivity, "Пароль не найден", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@PasswordViewActivity, "Ошибка загрузки", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        btnGenerate.setOnClickListener {
            val generated = PasswordGenerator.generate(
                length = 16,
                includeUppercase = true,
                includeLowercase = true,
                includeDigits = true,
                includeSymbols = true
            )
            etPassword.setText(generated)
            Toast.makeText(this, "Пароль сгенерирован", Toast.LENGTH_SHORT).show()
        }

        btnCopyPassword.setOnClickListener {
            val password = etPassword.text?.toString()?.trim().orEmpty()
            if (password.isNotEmpty()) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Пароль", password)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Пароль скопирован", Toast.LENGTH_SHORT).show()
            }
        }

        btnCopyUsername.setOnClickListener {
            val username = etUsername.text?.toString()?.trim().orEmpty()
            if (username.isNotEmpty()) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Логин", username)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Логин скопирован", Toast.LENGTH_SHORT).show()
            }
        }

        btnSave.setOnClickListener {
            val title = etTitle.text?.toString()?.trim().orEmpty()
            val username = etUsername.text?.toString()?.trim().orEmpty()
            val password = etPassword.text?.toString()?.trim().orEmpty()
            val url = etUrl.text?.toString()?.trim().orEmpty()
            val notes = etNotes.text?.toString()?.trim().orEmpty()

            if (title.isEmpty()) {
                Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    if (passwordId > 0) {
                        val existing = getDb().passwordDao().getById(passwordId)
                        if (existing != null) {
                            getDb().passwordDao().update(
                                existing.copy(
                                    title = title,
                                    username = username,
                                    password = password,
                                    url = url,
                                    notes = notes
                                )
                            )
                            Toast.makeText(this@PasswordViewActivity, "Пароль сохранен", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    } else {
                        getDb().passwordDao().insert(
                            Password(
                                title = title,
                                username = username,
                                password = password,
                                url = url,
                                notes = notes,
                                ts = System.currentTimeMillis()
                            )
                        )
                        Toast.makeText(this@PasswordViewActivity, "Пароль создан", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@PasswordViewActivity, "Ошибка сохранения", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}

