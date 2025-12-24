package com.crypto.container.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.security.Profile
import com.crypto.container.security.ProfileManager
import com.crypto.container.security.SecureFlags

class MainActivity : AppCompatActivity() {

    private lateinit var profileManager: ProfileManager
    private lateinit var adapter: ProfileAdapter
    private lateinit var rvProfiles: RecyclerView
    private lateinit var btnCreate: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_main)

        profileManager = ProfileManager(this)

        rvProfiles = findViewById(R.id.rvProfiles)
        btnCreate = findViewById(R.id.btnCreate)

        adapter = ProfileAdapter(emptyList()) { profile ->
            profileManager.setCurrentProfile(profile)
            startActivity(Intent(this, UnlockActivity::class.java))
        }

        rvProfiles.layoutManager = LinearLayoutManager(this)
        rvProfiles.adapter = adapter

        btnCreate.setOnClickListener {
            startActivity(Intent(this, AppSelectionActivity::class.java))
        }

        updateUI()
    }

    private fun updateUI() {
        val profiles = profileManager.getProfiles()
        if (profiles.isNotEmpty()) {
            rvProfiles.visibility = View.VISIBLE
            btnCreate.visibility = View.GONE
            adapter.updateProfiles(profiles)
        } else {
            rvProfiles.visibility = View.GONE
            btnCreate.visibility = View.VISIBLE
        }
    }
}