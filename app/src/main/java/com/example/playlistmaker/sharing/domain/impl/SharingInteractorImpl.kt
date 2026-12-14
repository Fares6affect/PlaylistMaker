package com.example.playlistmaker.sharing.domain.impl

import com.example.playlistmaker.sharing.domain.api.ExternalNavigator
import com.example.playlistmaker.sharing.domain.api.SharingInteractor

class SharingInteractorImpl(
    private val externalNavigator: ExternalNavigator
): SharingInteractor {
    override fun share() {
        externalNavigator.share()
    }

    override fun support() {
        externalNavigator.support()
    }

    override fun doc() {
        externalNavigator.doc()
    }
}