package com.example.playlistmaker.settings.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.playlistmaker.domain.api.SettingInteractor

class SettingViewModel(
    private val settingInteractor: SettingInteractor
): ViewModel() {
    private val isNightMode = MutableLiveData<Boolean>(settingInteractor.isNightMode())
    fun observeNightMode(): LiveData<Boolean> = isNightMode
    fun changeNightMode(isNewNightMode: Boolean){
        settingInteractor.setNightMode(isNewNightMode)
        isNightMode.value = isNewNightMode
    }
}