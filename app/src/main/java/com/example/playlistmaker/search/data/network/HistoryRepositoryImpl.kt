package com.example.playlistmaker.search.data.network

import com.example.playlistmaker.search.data.SearchHistory
import com.example.playlistmaker.search.domain.api.HistoryRepository
import com.example.playlistmaker.search.domain.models.Track

class HistoryRepositoryImpl(
    private val searchHistory: SearchHistory
): HistoryRepository {
    override fun getHistory(): List<Track> {
        return searchHistory.read().toList()
    }

    override fun addTrack(track: Track) {
        searchHistory.add(track)
    }

    override fun clearHistory() {
        searchHistory.clear()
    }
}