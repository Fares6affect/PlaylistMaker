package com.example.playlistmaker.settings.data.impl

import android.content.SharedPreferences
import com.example.playlistmaker.settings.domain.api.SettingRepository

class SettingRepositoryImpl(
    private val sharedPrefs: SharedPreferences
): SettingRepository {
    companion object{
        private const val NIGHT_MODE="night_mode"
    }

    override fun isNightMode(): Boolean {
        return sharedPrefs.getBoolean(NIGHT_MODE,false)
    }

    override fun setNightMode(isNightMode: Boolean) {
        sharedPrefs.edit()
            .putBoolean(NIGHT_MODE, isNightMode)
            .apply()
    }
}