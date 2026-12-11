package com.example.playlistmaker.settings.presentation

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.playlistmaker.settings.domain.api.SettingInteractor
import com.example.playlistmaker.sharing.domain.api.SharingInteractor

class SettingViewModel(
    private val settingInteractor: SettingInteractor,
    private val sharingInteractor: SharingInteractor
): ViewModel() {
    companion object{
        fun getFactory(
            settingInteractor: SettingInteractor,
            sharingInteractor: SharingInteractor
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingViewModel(settingInteractor,sharingInteractor)
            }
        }
    }
    private val isNightMode = MutableLiveData<Boolean>(settingInteractor.isNightMode())
    fun observeNightMode(): LiveData<Boolean> = isNightMode
    fun changeNightMode(isNewNightMode: Boolean){
        settingInteractor.setNightMode(isNewNightMode)
        isNightMode.value = isNewNightMode
    }

    fun onShareClicked(){
        sharingInteractor.share()
    }

    fun onSupportClicked(){
        sharingInteractor.support()
    }

    fun onDocClicked(){
        sharingInteractor.doc()
    }
}