package com.example.playlistmaker.di

import com.example.playlistmaker.search.presentation.SearchViewModel
import com.example.playlistmaker.settings.presentation.SettingViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module{
    viewModel{
        SearchViewModel(get(),get())
    }

    viewModel{
        SettingViewModel(get(),get())
    }
}