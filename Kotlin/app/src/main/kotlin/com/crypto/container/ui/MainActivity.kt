package com.crypto.container.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.db.AppDatabase
import com.crypto.container.security.Profile
import com.crypto.container.security.ProfileManager
import com.crypto.container.security.SecureFlags
import com.crypto.container.util.PermissionManager

class MainActivity : AppCompatActivity() {

    private lateinit var profileManager: ProfileManager
    private lateinit var adapter: ProfileAdapter
    private val PERMISSION_REQUEST_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_main)

        profileManager = ProfileManager(this)

        // Проверяем и запрашиваем разрешения
        checkAndRequestPermissions()

        setupUI()
    }
    
    private fun checkAndRequestPermissions() {
        if (!PermissionManager.hasAllPermissions(this)) {
            val missing = PermissionManager.getMissingPermissions(this)
            val message = buildString {
                append("Для полноценного клонирования приложений необходимо предоставить следующие разрешения:\n\n")
                missing.forEachIndexed { index, perm ->
                    append("${index + 1}. $perm\n")
                }
                append("\nНажмите 'ОК' для перехода в настройки.")
            }
            
            AlertDialog.Builder(this)
                .setTitle("Требуются разрешения")
                .setMessage(message)
                .setPositiveButton("Предоставить") { _, _ ->
                    PermissionManager.requestAllPermissions(this, PERMISSION_REQUEST_CODE)
                }
                .setNegativeButton("Позже", null)
                .setCancelable(false)
                .show()
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == PERMISSION_REQUEST_CODE || requestCode == 2000) {
            val allGranted = grantResults.all { it == android.content.pm.PackageManager.PERMISSION_GRANTED }
            
            if (allGranted && PermissionManager.hasAllPermissions(this)) {
                Toast.makeText(this, "Все разрешения предоставлены!", Toast.LENGTH_SHORT).show()
            } else {
                val stillMissing = PermissionManager.getMissingPermissions(this)
                if (stillMissing.isNotEmpty()) {
                    Toast.makeText(
                        this, 
                        "Некоторые разрешения не предоставлены. Функционал может быть ограничен.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        // Обработка результата активации Device Admin
        if (requestCode == 1000) {
            if (com.crypto.container.util.WorkProfileManager.isDeviceAdminActive(this)) {
                Toast.makeText(this, "Device Admin активирован! Теперь можно создавать изолированные клоны.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Device Admin не активирован. Изоляция данных будет ограничена.", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Проверяем разрешения при возврате на экран
        if (!PermissionManager.hasAllPermissions(this)) {
            checkAndRequestPermissions()
        }
        // Обновляем список при возврате на экран
        if (::adapter.isInitialized) {
            adapter.updateProfiles(profileManager.getProfiles())
        }
    }

    private fun setupUI() {
        val rvProfiles = findViewById<RecyclerView>(R.id.rvProfiles)

        adapter = ProfileAdapter(
            profileManager.getProfiles(), 
            { profile ->
                if (profile.isAppClone && profile.originalPackageName != null) {
                    // Запускаем клонированное приложение с изоляцией данных
                    com.crypto.container.util.AppLauncher.launchClonedApp(this, profile)
                } else {
                    // Обычный профиль - открываем контейнер
                    AppDatabase.setCurrentProfile(profile.name)
                    startActivity(Intent(this, UnlockActivity::class.java))
                }
            }, 
            packageManager, 
            profileManager
        )

        rvProfiles.layoutManager = LinearLayoutManager(this)
        rvProfiles.adapter = adapter

        findViewById<android.view.View>(R.id.btnCreate).setOnClickListener {
            // Открыть выбор приложений для клонирования
            startActivity(Intent(this, AppSelectionActivity::class.java))
        }
    }

}