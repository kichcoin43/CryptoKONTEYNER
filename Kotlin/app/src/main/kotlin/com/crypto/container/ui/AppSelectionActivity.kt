package com.crypto.container.ui

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.security.Profile
import com.crypto.container.security.ProfileManager
import com.crypto.container.security.SecureFlags

class AppSelectionActivity : AppCompatActivity() {

    private lateinit var adapter: AppAdapter
    private lateinit var rvApps: RecyclerView
    private lateinit var etSearch: EditText
    private var allApps: List<AppInfo> = emptyList()
    private var pendingApp: AppInfo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_app_selection)

        rvApps = findViewById(R.id.rvApps)
        etSearch = findViewById(R.id.etSearch)

        adapter = AppAdapter(emptyList()) { app ->
            // Create clone for this app
            val profileManager = ProfileManager(this)
            val cloneNumber = profileManager.getNextCloneNumber(app.packageName)
            val cloneId = "${app.packageName}_clone_${System.currentTimeMillis()}"
            val displayName = if (cloneNumber == 1) app.name else "${app.name} (${cloneNumber})"
            
            val profile = Profile(
                name = cloneId,
                displayName = displayName,
                originalPackageName = app.packageName,
                cloneId = cloneId
            )
            
            // Сохраняем выбранное приложение для создания клона после получения разрешений
            pendingApp = app
            
            // Проверяем и запрашиваем все необходимые разрешения для изоляции
            if (!com.crypto.container.util.PermissionManager.hasAllPermissions(this)) {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Требуются разрешения")
                    .setMessage("Для создания изолированного клона необходимо предоставить Device Admin права и другие разрешения.\n\nЭто необходимо для полной изоляции данных приложений.")
                    .setPositiveButton("Предоставить") { _: android.content.DialogInterface, _: Int ->
                        com.crypto.container.util.PermissionManager.requestAllPermissions(
                            this,
                            2000
                        )
                    }
                    .setNegativeButton("Отмена") { _: android.content.DialogInterface, _: Int ->
                        pendingApp = null
                    }
                    .setCancelable(false)
                    .show()
                return@AppAdapter
            }
            
            // Если все разрешения есть, создаем клон
            createCloneForApp(app)
            
            // Создаем Work Profile для изоляции данных
            val profileCreated = com.crypto.container.util.WorkProfileManager.createWorkProfile(
                this,
                profile
            )
            
            // Создаем изолированную директорию для данных клона
            val cloneCreated = com.crypto.container.util.AppCloneManager.cloneAppData(
                this,
                profile,
                app.packageName
            )
            
            if (cloneCreated && profileCreated) {
                profileManager.addProfile(profile)
                profileManager.setCurrentProfile(profile)
                
                // Сразу запускаем клонированное приложение без PIN
                val launched = com.crypto.container.util.AppLauncher.launchClonedApp(this, profile)
                
                if (launched) {
                    android.widget.Toast.makeText(
                        this,
                        "Изолированный клон создан! Запускаем приложение...",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    // Если не удалось запустить, просто возвращаемся на главный экран
                    finish()
                }
            } else {
                android.widget.Toast.makeText(
                    this,
                    "Ошибка создания клона. Проверьте разрешения.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }

        rvApps.layoutManager = LinearLayoutManager(this)
        rvApps.adapter = adapter

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterApps(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        loadApps()
    }
    
    private fun createCloneForApp(app: AppInfo) {
        val profileManager = ProfileManager(this)
        val cloneNumber = profileManager.getNextCloneNumber(app.packageName)
        val cloneId = "${app.packageName}_clone_${System.currentTimeMillis()}"
        val displayName = if (cloneNumber == 1) app.name else "${app.name} (${cloneNumber})"
        
        val profile = Profile(
            name = cloneId,
            displayName = displayName,
            originalPackageName = app.packageName,
            cloneId = cloneId
        )
        
        // Создаем Work Profile для изоляции данных
        val profileCreated = com.crypto.container.util.WorkProfileManager.createWorkProfile(
            this,
            profile
        )
        
        // Создаем изолированную директорию для данных клона
        val cloneCreated = com.crypto.container.util.AppCloneManager.cloneAppData(
            this,
            profile,
            app.packageName
        )
        
        if (cloneCreated && profileCreated) {
            profileManager.addProfile(profile)
            profileManager.setCurrentProfile(profile)
            
            // Сразу запускаем клонированное приложение без PIN
            val launched = com.crypto.container.util.AppLauncher.launchClonedApp(this, profile)
            
            if (launched) {
                android.widget.Toast.makeText(
                    this,
                    "Изолированный клон создан! Запускаем приложение...",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                finish()
            } else {
                finish()
            }
        } else {
            android.widget.Toast.makeText(
                this,
                "Ошибка создания клона. Проверьте разрешения.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
    
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        
        // Обработка результата активации Device Admin
        if (requestCode == 1000) {
            if (com.crypto.container.util.WorkProfileManager.isDeviceAdminActive(this)) {
                android.widget.Toast.makeText(
                    this,
                    "Device Admin активирован! Создаем клон...",
                    android.widget.Toast.LENGTH_SHORT
                ).show()
                // Если есть отложенное приложение, создаем клон
                pendingApp?.let { app ->
                    createCloneForApp(app)
                    pendingApp = null
                }
            } else {
                android.widget.Toast.makeText(
                    this,
                    "Device Admin не активирован. Изоляция данных будет ограничена.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                pendingApp = null
            }
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        if (requestCode == 2000) {
            // После получения разрешений пытаемся создать клон
            if (com.crypto.container.util.PermissionManager.hasAllPermissions(this)) {
                pendingApp?.let { app ->
                    createCloneForApp(app)
                    pendingApp = null
                }
            }
        }
    }

    private fun loadApps() {
        val pm = packageManager
        val currentPackageName = packageName
        allApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { 
                val packageName = it.packageName
                // Исключаем системные приложения и само приложение
                !packageName.startsWith("com.android") &&
                !packageName.startsWith("android") &&
                !packageName.startsWith("com.google.android.gms") &&
                packageName != currentPackageName &&
                pm.getLaunchIntentForPackage(packageName) != null
            }
            .map { appInfo ->
                AppInfo(
                    name = pm.getApplicationLabel(appInfo).toString(),
                    packageName = appInfo.packageName,
                    icon = pm.getApplicationIcon(appInfo)
                )
            }
            .sortedBy { it.name }

        adapter.updateApps(allApps)
    }

    private fun filterApps(query: String) {
        val filtered = if (query.isBlank()) {
            allApps
        } else {
            val lowerQuery = query.lowercase()
            allApps.filter {
                it.name.lowercase().contains(lowerQuery) ||
                it.packageName.lowercase().contains(lowerQuery)
            }
        }
        adapter.updateApps(filtered)
    }
}