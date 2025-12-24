package com.crypto.container.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.crypto.container.R
import com.crypto.container.db.AppDatabase
import com.crypto.container.security.Crypto
import com.crypto.container.security.PinVault
import com.crypto.container.security.Profile
import com.crypto.container.security.ProfileManager
import com.crypto.container.security.SecureFlags

class UnlockActivity : AppCompatActivity() {

    private lateinit var vault: PinVault
    private lateinit var currentProfile: Profile
    private var passphrase: ByteArray? = null
    private var unlocked = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_unlock)
        
        val profileManager = ProfileManager(this)
        val profile = profileManager.getCurrentProfile()
        if (profile == null) {
            Toast.makeText(this, "Профиль не выбран", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentProfile = profile
        
        vault = PinVault(this, currentProfile.name)

        val etPin = findViewById<EditText>(R.id.etPin)
        val btnUnlock = findViewById<Button>(R.id.btnUnlock)
        val btnBio = findViewById<Button>(R.id.btnBiometric)

        btnUnlock.setOnClickListener {
            val pin = etPin.text?.toString()?.trim().orEmpty()
            
            if (pin.length < 6) {
                Toast.makeText(this, "PIN должен содержать минимум 6 символов", 
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!vault.isInitialized()) {
                // Первоначальная настройка
                setupNewPin(pin)
            } else {
                // Проверка существующего PIN
                verifyPin(pin)
            }
        }

        btnBio.setOnClickListener {
            authenticateWithBiometrics()
        }
    }

    private fun setupNewPin(pin: String) {
        val salt = Crypto.randomSalt()
        val hash = Crypto.pinHash(pin, salt)
        val dbKey = Crypto.deriveKeyFromPin(pin, salt, 150_000, 256)
        
        vault.setPin(hash, Crypto.b64(salt))
        vault.setDbKey(Crypto.b64(dbKey))
        
        passphrase = dbKey
        
        Toast.makeText(this, "PIN успешно создан!", Toast.LENGTH_SHORT).show()
        proceedToHome()
    }

    private fun verifyPin(pin: String) {
        val salt = Crypto.fromB64(vault.salt() ?: return)
        val storedHash = vault.pinHash() ?: return
        
        if (Crypto.pinHash(pin, salt) == storedHash) {
            passphrase = vault.dbKey()?.let { Crypto.fromB64(it) }
            
            if (passphrase == null) {
                val k = Crypto.deriveKeyFromPin(pin, salt, 150_000, 256)
                vault.setDbKey(Crypto.b64(k))
                passphrase = k
            }
            
            proceedToHome()
        } else {
            Toast.makeText(this, "Неверный PIN-код", Toast.LENGTH_SHORT).show()
        }
    }

    private fun authenticateWithBiometrics() {
        val bm = BiometricManager.from(this)
        
        if (bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) 
            != BiometricManager.BIOMETRIC_SUCCESS) {
            Toast.makeText(this, "Биометрическая аутентификация недоступна", 
                Toast.LENGTH_SHORT).show()
            return
        }

        val prompt = BiometricPrompt(
            this,
            ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    super.onAuthenticationSucceeded(result)
                    
                    passphrase = vault.dbKey()?.let { Crypto.fromB64(it) }
                    
                    if (passphrase == null && vault.isInitialized()) {
                        Toast.makeText(
                            this@UnlockActivity,
                            "Сначала войдите по PIN для инициализации ключа",
                            Toast.LENGTH_LONG
                        ).show()
                        return
                    }
                    
                    proceedToHome()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(this@UnlockActivity, 
                        "Ошибка: $errString", Toast.LENGTH_SHORT).show()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(this@UnlockActivity, 
                        "Аутентификация не удалась", Toast.LENGTH_SHORT).show()
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Вход в криптоконтейнер")
            .setSubtitle("Используйте биометрию для входа")
            .setNegativeButtonText("Отмена")
            .build()

        prompt.authenticate(info)
    }

    override fun onPause() {
        super.onPause()
        
        if (!unlocked) return
        
        if (vault.autoLock()) {
            AppDatabase.clear()
            finish()
        }
    }

    private fun proceedToHome() {
        val pass = passphrase ?: ByteArray(0)
        
        try {
            AppDatabase.setCurrentProfile(currentProfile.name)
            AppDatabase.clear()
            AppDatabase.get(this, pass, currentProfile.name)
            
            unlocked = true
            
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка открытия базы данных", 
                Toast.LENGTH_LONG).show()
        }
    }
}