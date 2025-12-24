package com.crypto.container.ui

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.crypto.container.R
import com.crypto.container.files.ContainerBackup
import com.crypto.container.security.PinVault
import com.crypto.container.security.SecureFlags
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsActivity : AppCompatActivity() {

    private lateinit var vault: PinVault
    private lateinit var tvStatus: TextView

    private val exportFile = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            val pass = findViewById<EditText>(R.id.etBackupPass)
                .text?.toString()?.trim().orEmpty()
            
            if (pass.isBlank()) {
                Toast.makeText(this, "Введите пароль для экспорта", 
                    Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }

            exportContainer(pass, uri)
        }
    }

    private val importFile = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val pass = findViewById<EditText>(R.id.etBackupPass)
                .text?.toString()?.trim().orEmpty()
            
            if (pass.isBlank()) {
                Toast.makeText(this, "Введите пароль для импорта", 
                    Toast.LENGTH_SHORT).show()
                return@registerForActivityResult
            }

            importContainer(pass, uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_settings)

        vault = PinVault(this)
        tvStatus = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupSecuritySettings()
        setupBackupRestore()
    }

    private fun setupSecuritySettings() {
        val cbBlockScreenshots = findViewById<CheckBox>(R.id.cbBlockScreenshots)
        val cbAutoLock = findViewById<CheckBox>(R.id.cbAutoLock)

        cbBlockScreenshots.isChecked = vault.flagSecure()
        cbAutoLock.isChecked = vault.autoLock()

        cbBlockScreenshots.setOnCheckedChangeListener { _, isChecked ->
            vault.setFlagSecure(isChecked)
            SecureFlags.apply(this)
            
            val status = if (isChecked) "включен" else "выключен"
            Toast.makeText(this, "Запрет скриншотов $status", 
                Toast.LENGTH_SHORT).show()
        }

        cbAutoLock.setOnCheckedChangeListener { _, isChecked ->
            vault.setAutoLock(isChecked)
            
            val status = if (isChecked) "включена" else "выключена"
            Toast.makeText(this, "Автоблокировка $status", 
                Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupBackupRestore() {
        findViewById<Button>(R.id.btnExport).setOnClickListener {
            val filename = "container_${System.currentTimeMillis()}.ccpkg"
            exportFile.launch(filename)
        }

        findViewById<Button>(R.id.btnImport).setOnClickListener {
            importFile.launch(arrayOf("application/octet-stream", "*/*"))
        }
    }

    private fun exportContainer(password: String, uri: android.net.Uri) {
        tvStatus.text = "Экспорт контейнера..."
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val bytes = ContainerBackup.exportAll(this@SettingsActivity, password)
                
                contentResolver.openOutputStream(uri)?.use { 
                    it.write(bytes) 
                }

                withContext(Dispatchers.Main) {
                    tvStatus.text = "✓ Экспорт завершён успешно"
                    Toast.makeText(
                        this@SettingsActivity,
                        "Контейнер экспортирован",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    tvStatus.text = "✗ Ошибка экспорта: ${e.message}"
                    Toast.makeText(
                        this@SettingsActivity,
                        "Ошибка: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun importContainer(password: String, uri: android.net.Uri) {
        tvStatus.text = "Импорт контейнера..."
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val bytes = contentResolver.openInputStream(uri)?.use { 
                    it.readBytes() 
                } ?: ByteArray(0)

                if (bytes.isEmpty()) {
                    withContext(Dispatchers.Main) {
                        tvStatus.text = "✗ Ошибка чтения файла"
                    }
                    return@launch
                }

                val ok = ContainerBackup.importAll(
                    this@SettingsActivity, 
                    bytes, 
                    password
                )

                withContext(Dispatchers.Main) {
                    if (ok) {
                        tvStatus.text = "✓ Импорт выполнен. Перезапустите приложение."
                        Toast.makeText(
                            this@SettingsActivity,
                            "Импорт завершён. Перезапустите приложение и войдите заново.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        tvStatus.text = "✗ Ошибка импорта (неверный пароль?)"
                        Toast.makeText(
                            this@SettingsActivity,
                            "Ошибка импорта. Проверьте пароль.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    tvStatus.text = "✗ Ошибка: ${e.message}"
                    Toast.makeText(
                        this@SettingsActivity,
                        "Ошибка: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}