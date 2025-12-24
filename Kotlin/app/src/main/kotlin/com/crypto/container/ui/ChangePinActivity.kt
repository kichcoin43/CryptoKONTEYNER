package com.crypto.container.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.crypto.container.R
import com.crypto.container.security.Crypto
import com.crypto.container.security.PinVault
import com.crypto.container.security.SecureFlags

class ChangePinActivity : AppCompatActivity() {

    private lateinit var vault: PinVault

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_change_pin)

        vault = PinVault(this)

        val etOldPin = findViewById<EditText>(R.id.etOldPin)
        val etNewPin = findViewById<EditText>(R.id.etNewPin)
        val etConfirmPin = findViewById<EditText>(R.id.etConfirmPin)
        val btnChange = findViewById<Button>(R.id.btnChangePin)

        btnChange.setOnClickListener {
            val oldPin = etOldPin.text?.toString()?.trim().orEmpty()
            val newPin = etNewPin.text?.toString()?.trim().orEmpty()
            val confirmPin = etConfirmPin.text?.toString()?.trim().orEmpty()

            if (oldPin.length < 6 || newPin.length < 6) {
                Toast.makeText(this, "PIN должен содержать минимум 6 символов", 
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPin != confirmPin) {
                Toast.makeText(this, "Новые PIN-коды не совпадают", 
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val salt = Crypto.fromB64(vault.salt() ?: return@setOnClickListener)
            val storedHash = vault.pinHash() ?: return@setOnClickListener

            if (Crypto.pinHash(oldPin, salt) != storedHash) {
                Toast.makeText(this, "Неверный текущий PIN-код", 
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Обновляем PIN
            val newSalt = Crypto.randomSalt()
            val newHash = Crypto.pinHash(newPin, newSalt)
            val newDbKey = Crypto.deriveKeyFromPin(newPin, newSalt, 150_000, 256)

            vault.setPin(newHash, Crypto.b64(newSalt))
            vault.setDbKey(Crypto.b64(newDbKey))

            Toast.makeText(this, "PIN-код успешно изменен", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}

