package com.example.playlistmaker.search.domain.impl

import com.example.playlistmaker.search.domain.Resource
import com.example.playlistmaker.search.domain.api.SearchHistoryInteractor
import com.example.playlistmaker.search.domain.api.SearchHistoryRepository
import com.example.playlistmaker.search.domain.models.Track

class SearchHistoryInteractorImpl(
    private val repository: SearchHistoryRepository
): SearchHistoryInteractor {
    override fun getHistory(consumer: SearchHistoryInteractor.HistoryConsumer) {
        consumer.consume((repository.getHistory() as Resource.Success).data)
    }

    override fun saveToHistory(track: Track) {
        repository.saveToHistory(track)
    }
}