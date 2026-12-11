package com.example.playlistmaker.search.domain.api

import com.example.playlistmaker.search.domain.models.Track

interface SearchHistoryInteractor {
    fun saveToHistory(track: Track)
    fun getHistory(consumer: HistoryConsumer)

    interface HistoryConsumer{
        fun consume(searchHistory:List<Track>?)
    }
}