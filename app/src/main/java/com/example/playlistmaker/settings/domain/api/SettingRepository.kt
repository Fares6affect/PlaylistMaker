package com.example.playlistmaker.settings.domain.api

interface SettingRepository {
    fun isNightMode(): Boolean
    fun setNightMode(isNightMode: Boolean)
}