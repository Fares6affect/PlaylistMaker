package com.example.playlistmaker.domain.api

import com.example.playlistmaker.search.domain.models.Track

interface HistoryRepository {
    fun getHistory():List<Track>
    fun addTrack(track: Track)
    fun clearHistory()
}