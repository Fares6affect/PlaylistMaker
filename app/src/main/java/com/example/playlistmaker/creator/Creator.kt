package com.example.playlistmaker.creator

import android.content.Context
import com.example.playlistmaker.search.data.SearchHistory
import com.example.playlistmaker.search.data.SearchHistoryRepositoryImpl
import com.example.playlistmaker.search.data.TrackRepositoryImpl
import com.example.playlistmaker.search.data.network.HistoryRepositoryImpl
import com.example.playlistmaker.search.data.network.RetrofitNetworkClient
import com.example.playlistmaker.search.data.storage.PrefsStorageClient
import com.example.playlistmaker.search.domain.api.HistoryInteractor
import com.example.playlistmaker.search.domain.api.HistoryRepository
import com.example.playlistmaker.search.domain.api.SearchHistoryInteractor
import com.example.playlistmaker.search.domain.api.SearchHistoryRepository
import com.example.playlistmaker.search.domain.api.TrackInteractor
import com.example.playlistmaker.search.domain.api.TrackRepository
import com.example.playlistmaker.search.domain.impl.HistoryInteractorImpl
import com.example.playlistmaker.search.domain.impl.SearchHistoryInteractorImpl
import com.example.playlistmaker.search.domain.impl.TrackInteractorImpl
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.settings.data.impl.SettingRepositoryImpl
import com.example.playlistmaker.settings.domain.api.SettingInteractor
import com.example.playlistmaker.settings.domain.api.SettingRepository
import com.example.playlistmaker.settings.domain.impl.SettingInteractorImpl
import com.example.playlistmaker.sharing.data.impl.SettingNavigation
import com.example.playlistmaker.sharing.domain.api.SharingInteractor
import com.example.playlistmaker.sharing.domain.impl.SharingInteractorImpl
import com.google.gson.reflect.TypeToken

object Creator {
    private fun getTrackRepository(): TrackRepository {
        return TrackRepositoryImpl(RetrofitNetworkClient())
    }

    fun provideTrackInteractor(): TrackInteractor {
        return TrackInteractorImpl(getTrackRepository())
    }

    private fun getSettingRepository(context: Context): SettingRepository {
        return SettingRepositoryImpl(
            context.getSharedPreferences("playlist_maker_preferences", Context.MODE_PRIVATE)
        )
    }

    fun provideSettingInteractor(context: Context): SettingInteractor {
        return SettingInteractorImpl(getSettingRepository(context))
    }

    private fun getHistoryRepository(context: Context): HistoryRepository {
        return HistoryRepositoryImpl(
            SearchHistory(
                context.getSharedPreferences("playlist_maker_preferences", Context.MODE_PRIVATE)
            )
        )
    }

    fun provideHistoryInteractor(context: Context): HistoryInteractor {
        return HistoryInteractorImpl(getHistoryRepository(context))
    }

    private fun getSearchHistoryRepository(context: Context, prefsName: String): SearchHistoryRepository{
        return SearchHistoryRepositoryImpl(
            PrefsStorageClient<ArrayList<Track>>(
                prefsName,
                context,
                "HISTORY",
                object : TypeToken<ArrayList<Track>>() {}.type
            )
        )
    }

    fun provideSearchHistoryRepository(context: Context, prefsName: String): SearchHistoryInteractor {
        return SearchHistoryInteractorImpl(getSearchHistoryRepository(context, prefsName))
    }

    fun provideSharingInteractor(context: Context): SharingInteractor {
        return SharingInteractorImpl(SettingNavigation(context))
    }
}