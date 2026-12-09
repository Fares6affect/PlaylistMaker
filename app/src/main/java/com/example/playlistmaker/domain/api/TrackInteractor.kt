package com.example.playlistmaker.domain.api

import com.example.playlistmaker.domain.models.Track

interface TrackInteractor {
    fun searchTracks(expression: String, consumer: TrackComsumer)

    interface TrackComsumer{
        fun consume(foundTracks: List<Track>)
        fun onError()
    }
}