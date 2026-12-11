package com.example.playlistmaker.settings.domain.api

interface SettingInteractor {
    fun isNightMode():Boolean
    fun setNightMode(isNightMode:Boolean)
}