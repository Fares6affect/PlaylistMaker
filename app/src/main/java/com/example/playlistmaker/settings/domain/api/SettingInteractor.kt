package com.example.playlistmaker.domain.api

interface SettingInteractor {
    fun isNightMode():Boolean
    fun setNightMode(isNightMode:Boolean)
}