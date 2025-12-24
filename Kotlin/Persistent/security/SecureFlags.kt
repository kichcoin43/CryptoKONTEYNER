package com.crypto.container.security

import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.crypto.container.App

object SecureFlags {
    
    fun apply(activity: AppCompatActivity) {
        val vault = PinVault(activity)
        val enabled = vault.flagSecure()
        
        App.blockScreenshots = enabled
        
        if (enabled) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        
        App.autoLock = vault.autoLock()
    }
}