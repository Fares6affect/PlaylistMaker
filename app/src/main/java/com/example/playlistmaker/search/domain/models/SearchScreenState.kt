package com.example.playlistmaker.search.domain.models

data class SearchScreenState(
    val tracks: List<Track> = emptyList(),
    val history: List<Track> = emptyList(),
    val isLoading: Boolean = false,
    val isEmpty: Boolean = false,
    val isError: Boolean = false
)