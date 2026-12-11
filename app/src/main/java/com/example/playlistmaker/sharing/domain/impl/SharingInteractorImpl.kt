package com.example.playlistmaker.sharing.domain.impl

import com.example.playlistmaker.sharing.data.impl.SettingNavigation
import com.example.playlistmaker.sharing.domain.api.SharingInteractor

class SharingInteractorImpl(
    private val settingNavigation: SettingNavigation
): SharingInteractor {
    override fun share() {
        settingNavigation.share()
    }

    override fun support() {
        settingNavigation.support()
    }

    override fun doc() {
        settingNavigation.doc()
    }
}