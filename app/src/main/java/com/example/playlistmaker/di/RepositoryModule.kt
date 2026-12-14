package com.example.playlistmaker.di

import com.example.playlistmaker.search.data.TrackRepositoryImpl
import com.example.playlistmaker.search.data.network.HistoryRepositoryImpl
import com.example.playlistmaker.search.domain.api.HistoryRepository
import com.example.playlistmaker.search.domain.api.TrackRepository
import com.example.playlistmaker.settings.data.impl.SettingRepositoryImpl
import com.example.playlistmaker.settings.domain.api.SettingRepository
import com.example.playlistmaker.sharing.data.impl.ExternalNavigatorImpl
import com.example.playlistmaker.sharing.domain.api.ExternalNavigator
import org.koin.dsl.module

val repositoryModule = module{
    single<TrackRepository>{
        TrackRepositoryImpl(get())
    }

    single<HistoryRepository>{
        HistoryRepositoryImpl(get())
    }

    single<SettingRepository>{
        SettingRepositoryImpl(get())
    }

    single<ExternalNavigator>{
        ExternalNavigatorImpl(get())
    }
}