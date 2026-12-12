package com.example.playlistmaker.di

import com.example.playlistmaker.medialibrary.presentation.FavoriteTracksViewModel
import com.example.playlistmaker.medialibrary.presentation.PlaylistsViewModel
import com.example.playlistmaker.player.presentation.PlayerViewModel
import com.example.playlistmaker.search.domain.models.Track
import com.example.playlistmaker.search.presentation.SearchViewModel
import com.example.playlistmaker.settings.presentation.SettingViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module{
    viewModel{
        SearchViewModel(get(),get())
    }

    viewModel{
        SettingViewModel(get(), get())
    }

    viewModel{
        (track: Track) ->
        PlayerViewModel(track, get())
    }

    viewModel{
        FavoriteTracksViewModel()
    }

    viewModel{
        PlaylistsViewModel()
    }
}