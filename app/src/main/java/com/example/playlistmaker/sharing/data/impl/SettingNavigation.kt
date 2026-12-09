package com.example.playlistmaker.sharing.data.impl

import android.app.Activity
import android.content.Intent
import android.net.Uri
import com.example.playlistmaker.R

class SettingNavigation(
    private val activity: Activity
) {
    fun share(){
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT,activity.getString(R.string.ref_educ))
        activity.startActivity(intent)
    }

    fun support(){
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.parse("mailto:")
        intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(activity.getString(R.string.email)))
        intent.putExtra(Intent.EXTRA_SUBJECT, activity.getString(R.string.theme_message))
        intent.putExtra(Intent.EXTRA_TEXT, activity.getString(R.string.main_message))
        activity.startActivity(intent)
    }

    fun doc(){
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setData(Uri.parse(activity.getString(R.string.ref_doc)))
        activity.startActivity(intent)
    }
}