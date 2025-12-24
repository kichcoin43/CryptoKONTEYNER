package com.crypto.container.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.crypto.container.R
import com.crypto.container.security.PinVault
import com.crypto.container.security.SecureFlags
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var vault: PinVault
    private lateinit var tvBiometricStatus: TextView
    private lateinit var switchBiometric: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_profile)

        vault = PinVault(this)

        setupViews()
        setupBiometric()
        updateBiometricStatus()
    }

    private fun setupViews() {
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.btnChangePin).setOnClickListener {
            startActivity(Intent(this, ChangePinActivity::class.java))
        }

        tvBiometricStatus = findViewById(R.id.tvBiometricStatus)
        switchBiometric = findViewById(R.id.switchBiometric)

        switchBiometric.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                enableBiometric()
            } else {
                disableBiometric()
            }
        }
    }

    private fun setupBiometric() {
        val bm = BiometricManager.from(this)
        val canUse = bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == 
                BiometricManager.BIOMETRIC_SUCCESS

        switchBiometric.isEnabled = canUse
        switchBiometric.isChecked = vault.biometricEnabled()

        if (!canUse) {
            tvBiometricStatus.text = "Биометрия недоступна на этом устройстве"
        }
    }

    private fun enableBiometric() {
        val bm = BiometricManager.from(this)
        
        if (bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) 
            != BiometricManager.BIOMETRIC_SUCCESS) {
            switchBiometric.isChecked = false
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
                    vault.setBiometricEnabled(true)
                    updateBiometricStatus()
                    Toast.makeText(this@ProfileActivity, 
                        "Биометрия включена", Toast.LENGTH_SHORT).show()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    switchBiometric.isChecked = false
                    Toast.makeText(this@ProfileActivity, 
                        "Ошибка: $errString", Toast.LENGTH_SHORT).show()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    switchBiometric.isChecked = false
                    Toast.makeText(this@ProfileActivity, 
                        "Аутентификация не удалась", Toast.LENGTH_SHORT).show()
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Включить биометрию")
            .setSubtitle("Подтвердите свою личность для включения биометрии")
            .setNegativeButtonText("Отмена")
            .build()

        prompt.authenticate(info)
    }

    private fun disableBiometric() {
        vault.setBiometricEnabled(false)
        updateBiometricStatus()
        Toast.makeText(this, "Биометрия отключена", Toast.LENGTH_SHORT).show()
    }

    private fun updateBiometricStatus() {
        if (vault.biometricEnabled()) {
            tvBiometricStatus.text = "✓ Биометрия включена"
        } else {
            tvBiometricStatus.text = "Биометрия отключена"
        }
    }
}

