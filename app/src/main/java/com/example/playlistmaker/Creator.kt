package com.example.playlistmaker

import android.content.Context
import com.example.playlistmaker.data.SearchHistory
import com.example.playlistmaker.data.network.HistoryRepositoryImpl
import com.example.playlistmaker.data.network.RetrofitNetworkClient
import com.example.playlistmaker.data.network.SettingRepositoryImpl
import com.example.playlistmaker.data.network.TrackRepositoryImpl
import com.example.playlistmaker.domain.api.HistoryInteractor
import com.example.playlistmaker.domain.api.HistoryRepository
import com.example.playlistmaker.domain.api.SettingInteractor
import com.example.playlistmaker.domain.api.SettingRepository
import com.example.playlistmaker.domain.api.TrackInteractor
import com.example.playlistmaker.domain.api.TrackRepository
import com.example.playlistmaker.domain.impl.HistoryInteractorImpl
import com.example.playlistmaker.domain.impl.SettingInteractorImpl
import com.example.playlistmaker.domain.impl.TrackInteractorImpl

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
}