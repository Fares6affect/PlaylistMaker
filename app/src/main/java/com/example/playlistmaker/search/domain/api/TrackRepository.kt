package com.example.playlistmaker.domain.api

import com.example.playlistmaker.search.domain.models.Track

interface TrackRepository {
    fun searchTracks(expression: String): List<Track>
}