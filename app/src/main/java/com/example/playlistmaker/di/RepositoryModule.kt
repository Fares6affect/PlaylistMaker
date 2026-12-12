package com.example.playlistmaker.di

import com.example.playlistmaker.search.data.SearchHistoryRepositoryImpl
import com.example.playlistmaker.search.data.TrackRepositoryImpl
import com.example.playlistmaker.search.data.network.HistoryRepositoryImpl
import com.example.playlistmaker.search.domain.api.HistoryRepository
import com.example.playlistmaker.search.domain.api.SearchHistoryRepository
import com.example.playlistmaker.search.domain.api.TrackRepository
import com.example.playlistmaker.settings.data.impl.SettingRepositoryImpl
import com.example.playlistmaker.settings.domain.api.SettingRepository
import org.koin.dsl.module

val repositoryModule = module{
    single<TrackRepository>{
        TrackRepositoryImpl(get())
    }

    single<SearchHistoryRepository>{
        SearchHistoryRepositoryImpl(get())
    }

    single<HistoryRepository>{
        HistoryRepositoryImpl(get())
    }

    single<SettingRepository>{
        SettingRepositoryImpl(get())
    }
}