package com.example.playlistmaker.search.domain.impl

import com.example.playlistmaker.search.domain.api.TrackInteractor
import com.example.playlistmaker.search.domain.api.TrackRepository
import java.util.concurrent.ExecutorService

class TrackInteractorImpl(
    private val repository: TrackRepository,
    private val executor: ExecutorService
    ): TrackInteractor {
    override fun searchTracks(expression: String, consumer: TrackInteractor.TrackComsumer) {
        executor.execute {
            try {
                consumer.consume(repository.searchTracks(expression))
            }catch(e: Exception){
                consumer.onError()
            }
        }
    }
}