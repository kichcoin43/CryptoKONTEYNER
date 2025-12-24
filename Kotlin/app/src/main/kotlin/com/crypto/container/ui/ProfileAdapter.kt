package com.crypto.container.ui

import android.content.pm.PackageManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.crypto.container.R
import com.crypto.container.security.Profile
import com.crypto.container.security.ProfileManager

class ProfileAdapter(
    private var profiles: List<Profile>,
    private val onProfileClick: (Profile) -> Unit,
    private val onDeleteProfile: (Profile) -> Unit = {},
    private val packageManager: PackageManager? = null,
    private val profileManager: ProfileManager? = null
) : RecyclerView.Adapter<ProfileAdapter.ProfileViewHolder>() {

    class ProfileViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvProfileName)
        val tvSubtitle: TextView = view.findViewById(R.id.tvProfileSubtitle)
        val ivIcon: ImageView = view.findViewById(R.id.ivAppIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProfileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_profile, parent, false)
        return ProfileViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProfileViewHolder, position: Int) {
        val profile = profiles[position]
        holder.tvName.text = profile.displayName
        
        if (profile.isAppClone && profile.originalPackageName != null && packageManager != null) {
            try {
                val appInfo = packageManager.getApplicationInfo(profile.originalPackageName, 0)
                val icon = packageManager.getApplicationIcon(appInfo)
                holder.ivIcon.setImageDrawable(icon)
                holder.ivIcon.visibility = View.VISIBLE
                
                val cloneCount = profileManager?.getClonesForApp(profile.originalPackageName)?.size ?: 1
                holder.tvSubtitle.text = if (cloneCount > 1) {
                    "Клон приложения • $cloneCount клонов"
                } else {
                    "Клон приложения"
                }
                holder.tvSubtitle.visibility = View.VISIBLE
            } catch (e: Exception) {
                holder.ivIcon.visibility = View.GONE
                holder.tvSubtitle.visibility = View.GONE
            }
        } else {
            holder.ivIcon.visibility = View.GONE
            holder.tvSubtitle.text = "Контейнер"
            holder.tvSubtitle.visibility = View.VISIBLE
        }
        
        holder.itemView.setOnClickListener { onProfileClick(profile) }
        holder.itemView.setOnLongClickListener {
            onDeleteProfile(profile)
            true
        }
    }

    override fun getItemCount() = profiles.size

    fun updateProfiles(newProfiles: List<Profile>) {
        profiles = newProfiles
        notifyDataSetChanged()
    }
}
