package com.example.playlistmaker.di

import com.example.playlistmaker.search.domain.api.HistoryInteractor
import com.example.playlistmaker.search.domain.api.SearchHistoryInteractor
import com.example.playlistmaker.search.domain.api.TrackInteractor
import com.example.playlistmaker.search.domain.impl.HistoryInteractorImpl
import com.example.playlistmaker.search.domain.impl.SearchHistoryInteractorImpl
import com.example.playlistmaker.search.domain.impl.TrackInteractorImpl
import com.example.playlistmaker.settings.data.impl.SettingRepositoryImpl
import com.example.playlistmaker.settings.domain.api.SettingInteractor
import com.example.playlistmaker.settings.domain.api.SettingRepository
import com.example.playlistmaker.settings.domain.impl.SettingInteractorImpl
import com.example.playlistmaker.sharing.data.impl.SettingNavigation
import com.example.playlistmaker.sharing.domain.api.SharingInteractor
import com.example.playlistmaker.sharing.domain.impl.SharingInteractorImpl
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

val interactorModule = module{
    single<TrackInteractor>{
        TrackInteractorImpl(get(),get())
    }

    single<SearchHistoryInteractor>{
        SearchHistoryInteractorImpl(get())
    }

    single<HistoryInteractor>{
        HistoryInteractorImpl(get())
    }

    single<ExecutorService>{
        Executors.newCachedThreadPool()
    }

    factory<SettingInteractor>{
        SettingInteractorImpl(get())
    }

    factory<SharingInteractor>{
        SharingInteractorImpl(get())
    }

    factory<SettingNavigation>{
        SettingNavigation(androidContext())
    }
}