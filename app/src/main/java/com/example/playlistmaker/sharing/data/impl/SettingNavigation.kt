package com.example.playlistmaker.sharing.data.impl

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.playlistmaker.R

class SettingNavigation(
    private val context: Context
) {
    fun share(){
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT,context.getString(R.string.ref_educ))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun support(){
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.parse("mailto:")
        intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(context.getString(R.string.email)))
        intent.putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.theme_message))
        intent.putExtra(Intent.EXTRA_TEXT, context.getString(R.string.main_message))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun doc(){
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setData(Uri.parse(context.getString(R.string.ref_doc)))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
}