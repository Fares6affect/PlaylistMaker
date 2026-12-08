package com.example.playlistmaker.domain.api

interface SettingRepository {
    fun isNightMode(): Boolean
    fun setNightMode(isNightMode: Boolean)
}