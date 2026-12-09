package com.example.playlistmaker.search.data

import com.example.playlistmaker.core.data.StorageClient
import com.example.playlistmaker.search.domain.Resource
import com.example.playlistmaker.search.domain.api.SearchHistoryRepository
import com.example.playlistmaker.search.domain.models.Track

class SearchHistoryRepositoryImpl(
    private val storage: StorageClient<ArrayList<Track>>
): SearchHistoryRepository {
    override fun saveToHistory(track: Track) {
        val tracks = storage.getData()?:arrayListOf()
        tracks.add(track)
        storage.storeData(tracks)
    }

    override fun getHistory(): Resource<List<Track>> {
        val tracks = storage.getData()?:listOf()
        return Resource.Success(tracks)
    }
}