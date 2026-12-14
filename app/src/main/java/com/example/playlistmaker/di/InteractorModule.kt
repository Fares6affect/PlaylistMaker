package com.example.playlistmaker.di

import com.example.playlistmaker.search.domain.api.HistoryInteractor
import com.example.playlistmaker.search.domain.api.TrackInteractor
import com.example.playlistmaker.search.domain.impl.HistoryInteractorImpl
import com.example.playlistmaker.search.domain.impl.TrackInteractorImpl
import com.example.playlistmaker.settings.domain.api.SettingInteractor
import com.example.playlistmaker.settings.domain.impl.SettingInteractorImpl
import com.example.playlistmaker.sharing.domain.api.SharingInteractor
import com.example.playlistmaker.sharing.domain.impl.SharingInteractorImpl
import org.koin.dsl.module

val interactorModule = module{
    single<TrackInteractor>{
        TrackInteractorImpl(get(),get())
    }

    single<HistoryInteractor>{
        HistoryInteractorImpl(get())
    }

    single<SettingInteractor>{
        SettingInteractorImpl(get())
    }

    single<SharingInteractor>{
        SharingInteractorImpl(get())
    }
}