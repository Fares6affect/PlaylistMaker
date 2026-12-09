package com.example.playlistmaker.settings.domain.impl

import com.example.playlistmaker.domain.api.SettingInteractor
import com.example.playlistmaker.domain.api.SettingRepository

class SettingInteractorImpl(
    private val repository: SettingRepository
): SettingInteractor {
    override fun isNightMode(): Boolean {
        return repository.isNightMode()
    }

    override fun setNightMode(isNightMode: Boolean) {
        repository.setNightMode(isNightMode)
    }
}