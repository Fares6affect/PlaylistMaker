package com.example.playlistmaker.search.presentation

import com.example.playlistmaker.search.domain.models.Track

data class SearchScreenState(
    val tracks: List<Track> = emptyList(),
    val history: List<Track> = emptyList(),
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false,
    val isError: Boolean = false
)