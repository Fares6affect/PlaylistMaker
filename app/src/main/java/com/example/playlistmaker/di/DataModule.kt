package com.example.playlistmaker.di

import android.content.Context
import android.content.SharedPreferences
import android.media.MediaPlayer
import com.example.playlistmaker.search.data.NetworkClient
import com.example.playlistmaker.search.data.SearchHistory
import com.example.playlistmaker.search.data.StorageClient
import com.example.playlistmaker.search.data.network.ITunesApi
import com.example.playlistmaker.search.data.network.RetrofitNetworkClient
import com.example.playlistmaker.search.data.storage.PrefsStorageClient
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.sharing.data.impl.SettingNavigation
import com.google.gson.Gson
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.reflect.Type
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

val dataModule = module {

    single<ITunesApi> {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ITunesApi::class.java)
    }

    single<NetworkClient>{
        RetrofitNetworkClient(get())
    }

    single{
        Gson()
    }

    single{
        SearchHistory(
            get(),
                get()
        )
    }

    single<SharedPreferences>{
        androidContext().getSharedPreferences(
            "HISTORY",
            Context.MODE_PRIVATE
        )
    }

    single<SettingNavigation>{
        SettingNavigation(androidContext())
    }

    single<ExecutorService>{
        Executors.newCachedThreadPool()
    }
    factory {
        MediaPlayer()
    }
    single<StorageClient<ArrayList<Track>>>{
        (dataKey:String, type: Type) ->
        PrefsStorageClient(get(),dataKey,type,get())
    }
}