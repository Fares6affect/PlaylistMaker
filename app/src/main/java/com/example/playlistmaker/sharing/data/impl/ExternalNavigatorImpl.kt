package com.example.playlistmaker.sharing.data.impl

import com.example.playlistmaker.sharing.domain.api.ExternalNavigator

class ExternalNavigatorImpl(
    private val settingNavigation: SettingNavigation
): ExternalNavigator {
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